import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { chatService } from '@/services/chatService'
import { chatWs } from '@/services/websocketService'
import { useAuthStore } from '@/stores/authStore'
import type { CreateGroupRequest, GroupEvent, OnlineStatusPayload } from '@/types'
import { UploadedAttachment } from '@/services/cloudinaryUpload'

// Types for the chat store (matching backend responses)
export interface RoomMember {
  memberId: number
  userId: number
  username: string
  avatarUrl?: string
  memberRole: 'MEMBER' | 'GROUP_ADMIN'
  isOnline: boolean
  joinedAt?: string
}

export interface AttachmentItem {
  attachmentId: number
  fileUrl: string
  fileType: 'IMAGE' | 'FILE'
  fileSize?: number
  uploadedAt: string
}

export interface MessageItem {
  messageId: number
  roomId: number
  chatType: string
  senderId: number
  senderUsername: string
  senderAvatarUrl?: string
  content: string | null
  status: string
  isAiTriggered: boolean
  isDeleted: boolean
  editedAt?: string | null
  sentAt: string
  attachments?: AttachmentItem[]
}

export interface ChatRoom {
  roomId: number
  roomType: 'PRIVATE' | 'GROUP'
  roomName: string | null
  createdBy: number
  ownerId: number
  createdAt?: string
  members?: RoomMember[]
  lastMessage?: MessageItem
  unreadCount?: number
}

export const useChatStore = defineStore('chat', () => {
  const rooms = ref<ChatRoom[]>([])
  const messages = ref<Map<number, MessageItem[]>>(new Map())
  const activeRoomId = ref<number | null>(null)
  const loading = ref(false)
  const onlineUserIds = ref<Set<number>>(new Set())
  const presenceByUserId = ref<Map<number, boolean>>(new Map())

  const activeRoom = computed(() =>
    rooms.value.find((r) => r.roomId === activeRoomId.value) ?? null,
  )

  const activeMessages = computed(() =>
    activeRoomId.value ? (messages.value.get(activeRoomId.value) ?? []) : [],
  )

  // ── WebSocket init ──────────────────────────────────────────────────────

  function initWebSocket() {
    chatWs.connect({
      onMessage: receiveMessage,
      onMessageEvent: handleMessageEvent,
      onPresence: handlePresence,
      onGroupEvent: handleGroupEvent,
      onRoomChanged: handleRoomChanged,
      onConnected: () => {
        // Subscribe to all existing group rooms
        rooms.value
          .filter((r) => r.roomType === 'GROUP')
          .forEach((r) => chatWs.subscribeToGroup(r.roomId))
      },
    })
  }

  function disconnectWebSocket() {
    chatWs.disconnect()
  }

  // ── Receive incoming message ────────────────────────────────────────────

  function receiveMessage(msg: MessageItem) {
    const rid = msg.roomId
    const existing = messages.value.get(rid) ?? []
    // Avoid duplicates
    if (!existing.find((m) => m.messageId === msg.messageId)) {
      messages.value.set(rid, [...existing, msg])
    }

    // Update lastMessage on the room
    const room = rooms.value.find((r) => r.roomId === rid)
    if (room) {
      room.lastMessage = msg
      // Bump unread if not active
      if (activeRoomId.value !== rid) {
        room.unreadCount = (room.unreadCount ?? 0) + 1
      }
    }
  }

  // ── Handle WS message events (MESSAGE_EDITED / MESSAGE_DELETED) ─────────

  function handleMessageEvent(eventType: string, payload: MessageItem) {
    const rid = payload.roomId
    const list = messages.value.get(rid)
    if (!list) return

    const idx = list.findIndex((m) => m.messageId === payload.messageId)
    if (idx === -1) return

    if (eventType === 'MESSAGE_EDITED' || eventType === 'MESSAGE_DELETED') {
      // Replace the message in-place (reactive update)
      const updated = [...list]
      updated[idx] = { ...updated[idx], ...payload }
      messages.value.set(rid, updated)

      // Update lastMessage if it was the last one
      const room = rooms.value.find((r) => r.roomId === rid)
      if (room?.lastMessage?.messageId === payload.messageId) {
        room.lastMessage = updated[idx]
      }
    }
  }

  // ── Presence handling ──────────────────────────────────────────────────

  function handlePresence(payload: OnlineStatusPayload) {
    if (payload.online) {
      onlineUserIds.value.add(payload.userId)
    } else {
      onlineUserIds.value.delete(payload.userId)
    }
    presenceByUserId.value = new Map(presenceByUserId.value).set(payload.userId, payload.online)
    // Update member isOnline in rooms
    for (const room of rooms.value) {
      if (room.members) {
        for (const m of room.members) {
          if (m.userId === payload.userId) {
            m.isOnline = payload.online
          }
        }
      }
    }
  }

  function handleRoomChanged() {
    fetchRooms().then(() => {
      rooms.value
        .filter((room) => room.roomType === 'GROUP')
        .forEach((room) => chatWs.subscribeToGroup(room.roomId))
    })
  }

  // ── Group events ───────────────────────────────────────────────────────

  function handleGroupEvent(groupId: number, event: GroupEvent) {
    if (event.type === 'MEMBER_LEFT' || event.type === 'MEMBER_REMOVED') {
      const room = rooms.value.find((r) => r.roomId === groupId)
      if (room?.members) {
        room.members = room.members.filter((m) => m.userId !== event.userId)
      }
    } else if (event.type === 'OWNER_CHANGED') {
      const room = rooms.value.find((r) => r.roomId === groupId)
      if (room && event.newOwnerId) {
        room.ownerId = event.newOwnerId
        // Promote new owner to GROUP_ADMIN
        if (room.members) {
          for (const m of room.members) {
            if (m.userId === event.newOwnerId) m.memberRole = 'GROUP_ADMIN'
          }
        }
      }
    } else if (event.type === 'MEMBER_ADDED') {
      // Re-fetch room to get updated members
      fetchRooms()
    }
  }

  // ── REST actions ───────────────────────────────────────────────────────

  async function fetchRooms() {
    loading.value = true
    try {
      const data = await chatService.getRooms()
      const fetched = data as ChatRoom[]

      // Giữ lại các direct room tạm thời (chưa có messages) đang được active
      // để tránh mất room khi navigate từ danh bạ sang chat
      if (activeRoomId.value !== null) {
        const activeInFetched = fetched.find((r) => r.roomId === activeRoomId.value)
        if (!activeInFetched) {
          const activeLocal = rooms.value.find((r) => r.roomId === activeRoomId.value)
          if (activeLocal) {
            fetched.unshift(activeLocal)
          }
        }
      }

      rooms.value = fetched
      onlineUserIds.value = new Set(
        rooms.value.flatMap((room) => room.members ?? []).filter((member) => member.isOnline).map((member) => member.userId),
      )
      presenceByUserId.value = new Map(
        rooms.value.flatMap((room) => room.members ?? []).map((member) => [member.userId, member.isOnline] as const),
      )
      rooms.value
        .filter((room) => room.roomType === 'GROUP')
        .forEach((room) => chatWs.subscribeToGroup(room.roomId))
    } finally {
      loading.value = false
    }
  }

  async function fetchMessages(roomId: number) {
    loading.value = true
    try {
      const msgs = await chatService.getMessages(roomId)
      messages.value.set(roomId, msgs as MessageItem[])
    } catch (err) {
      console.warn('[chatStore] fetchMessages failed for roomId', roomId, err)
      // Set empty messages to avoid stale state
      if (!messages.value.has(roomId)) {
        messages.value.set(roomId, [])
      }
    } finally {
      loading.value = false
    }
  }

  function selectRoom(roomId: number) {
    activeRoomId.value = roomId
    const room = rooms.value.find((r) => r.roomId === roomId)
    if (room) room.unreadCount = 0
    fetchMessages(roomId)
  }

  // ── Send message via WebSocket ──────────────────────────────────────────

  function sendMessage(content: string, attachments?: UploadedAttachment[]) {
    if (!activeRoomId.value) return
    const room = activeRoom.value
    if (!room) return

    if (room.roomType === 'GROUP') {
      chatWs.sendMessage({ chatType: 'GROUP', content, groupId: room.roomId, attachments })
    } else {
      const authStore = useAuthStore()
      const other = room.members?.find((m) => m.userId !== authStore.currentUser?.userId)
      if (other) {
        chatWs.sendMessage({ chatType: 'DIRECT', content, receiverId: other.userId, attachments })
      }
    }
  }

  // ── Edit message ───────────────────────────────────────────────────────

  async function editMessage(messageId: number, content: string) {
    const { data } = await import('@/services/api').then(({ default: api }) =>
      api.patch(`/chat/messages/${messageId}`, { content }),
    )
    // Optimistically update local state (WS broadcast will confirm)
    for (const [rid, list] of messages.value) {
      const idx = list.findIndex((m) => m.messageId === messageId)
      if (idx !== -1) {
        const updated = [...list]
        updated[idx] = { ...updated[idx], ...data }
        messages.value.set(rid, updated)
        break
      }
    }
    return data
  }

  // ── Delete message (soft) ─────────────────────────────────────────────

  async function deleteMessage(messageId: number) {
    const { data } = await import('@/services/api').then(({ default: api }) =>
      api.delete(`/chat/messages/${messageId}`),
    )
    // Optimistically mark deleted in local state
    for (const [rid, list] of messages.value) {
      const idx = list.findIndex((m) => m.messageId === messageId)
      if (idx !== -1) {
        const updated = [...list]
        updated[idx] = { ...updated[idx], isDeleted: true, content: null }
        messages.value.set(rid, updated)
        break
      }
    }
    return data
  }

  // ── Group management ───────────────────────────────────────────────────

  async function createGroup(groupName: string, memberIds: number[]) {
    const room = await chatService.createGroup({ groupName, memberIds })
    rooms.value.unshift(room as ChatRoom)
    chatWs.subscribeToGroup(room.roomId)
    return room
  }

  async function addMember(groupId: number, userId: number) {
    const updated = await chatService.addMember(groupId, userId)
    const idx = rooms.value.findIndex((r) => r.roomId === groupId)
    if (idx !== -1) rooms.value[idx] = updated as ChatRoom
  }

  async function removeMember(groupId: number, userId: number) {
    await chatService.removeMember(groupId, userId)
    const room = rooms.value.find((r) => r.roomId === groupId)
    if (room?.members) {
      room.members = room.members.filter((m) => m.userId !== userId)
    }
  }

  async function leaveGroup(groupId: number) {
    await chatService.leaveGroup(groupId)
    rooms.value = rooms.value.filter((r) => r.roomId !== groupId)
    chatWs.unsubscribeFromGroup(groupId)
    if (activeRoomId.value === groupId) activeRoomId.value = null
  }

  // ── Start a DIRECT chat with a user (no message yet, just open the window) ──

  function openDirectChat(userId: number, username: string, avatarUrl?: string) {
    const authStore = useAuthStore()
    const me = authStore.currentUser
    if (!me) return

    const rid = buildDirectRoomId(me.userId, userId)
    const existing = rooms.value.find((r) => r.roomId === rid)
    if (!existing) {
      rooms.value.unshift({
        roomId: rid,
        roomType: 'PRIVATE',
        roomName: null,
        createdBy: me.userId,
        ownerId: me.userId,
        members: [
          {
            memberId: me.userId,
            userId: me.userId,
            username: me.username,
            avatarUrl: undefined,
            memberRole: 'MEMBER',
            isOnline: true,
          },
          {
            memberId: userId,
            userId,
            username,
            avatarUrl,
            memberRole: 'MEMBER',
            isOnline: onlineUserIds.value.has(userId),
          },
        ],
        unreadCount: 0,
      })
    }
    selectRoom(rid)
  }

  function buildDirectRoomId(a: number, b: number): number {
    const lo = Math.min(a, b)
    const hi = Math.max(a, b)
    return lo * 1_000_000 + hi
  }

  return {
    rooms,
    messages,
    activeRoomId,
    activeRoom,
    activeMessages,
    loading,
    onlineUserIds,
    presenceByUserId,
    initWebSocket,
    disconnectWebSocket,
    fetchRooms,
    fetchMessages,
    sendMessage,
    editMessage,
    deleteMessage,
    selectRoom,
    receiveMessage,
    handlePresence,
    handleRoomChanged,
    createGroup,
    addMember,
    removeMember,
    leaveGroup,
    openDirectChat,
    buildDirectRoomId,
  }
})
