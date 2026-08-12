import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import type { Notification, OnlineStatusPayload, GroupEvent } from '@/types'

type MessageCallback = (data: any) => void
type MessageEventCallback = (eventType: string, data: any) => void
type PresenceCallback = (data: OnlineStatusPayload) => void
type GroupEventCallback = (groupId: number, data: GroupEvent) => void
type RoomChangedCallback = () => void
type NotificationCallback = (data: Notification) => void

interface QueuedMessage {
  chatType: 'DIRECT' | 'GROUP'
  content: string
  receiverId?: number
  groupId?: number
  attachments?: AttachmentPayload[]
}
interface AttachmentPayload {
  fileUrl: string
  fileType: 'IMAGE' | 'FILE'
  fileSize?: number
}

class ChatWebSocketService {
  private client: Client | null = null
  private subscribedGroups = new Set<number>()

  // Queue messages when not connected
  private pendingMessages: QueuedMessage[] = []

  private onMessageCb: MessageCallback | null = null
  private onMessageEventCb: MessageEventCallback | null = null
  private onPresenceCb: PresenceCallback | null = null
  private onGroupEventCb: GroupEventCallback | null = null
  private onRoomChangedCb: RoomChangedCallback | null = null
  private onNotificationCb: NotificationCallback | null = null

  connect(callbacks: {
    onMessage?: MessageCallback
    onMessageEvent?: MessageEventCallback
    onPresence?: PresenceCallback
    onGroupEvent?: GroupEventCallback
    onRoomChanged?: RoomChangedCallback
    onNotification?: NotificationCallback
    onConnected?: () => void
  }) {
    // Don't reconnect if already connected
    if (this.client?.connected) {
      callbacks.onConnected?.()
      return
    }

    this.onMessageCb = callbacks.onMessage ?? null
    this.onMessageEventCb = callbacks.onMessageEvent ?? null
    this.onPresenceCb = callbacks.onPresence ?? null
    this.onGroupEventCb = callbacks.onGroupEvent ?? null
    this.onRoomChangedCb = callbacks.onRoomChanged ?? null
    this.onNotificationCb = callbacks.onNotification ?? null

    const token = localStorage.getItem('token')

    this.client = new Client({
      webSocketFactory: () => new SockJS(`${window.location.origin}/ws`),
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 5000,

      onConnect: () => {
        console.log('[WS] STOMP connected')

        // Direct messages + edit/delete envelopes
        this.client?.subscribe('/user/queue/messages', (frame) => {
          const data = JSON.parse(frame.body)
          if (data?.type && data?.payload) {
            this.onMessageEventCb?.(data.type, data.payload)
          } else {
            this.onMessageCb?.(data)
          }
        })

        // Presence
        this.client?.subscribe('/topic/presence', (frame) => {
          const data: OnlineStatusPayload = JSON.parse(frame.body)
          this.onPresenceCb?.(data)
        })

        // Room membership changes
        this.client?.subscribe('/user/queue/group-events', (frame) => {
          const data = JSON.parse(frame.body)
          if (data?.type === 'ROOMS_CHANGED') {
            this.onRoomChangedCb?.()
          }
        })

        // Notifications
        this.client?.subscribe('/user/queue/notifications', (frame) => {
          const data: Notification = JSON.parse(frame.body)
          this.onNotificationCb?.(data)
        })

        // Re-subscribe to groups added before connect
        for (const gid of this.subscribedGroups) {
          this._subscribeGroup(gid)
        }

        // Flush pending messages
        const queued = [...this.pendingMessages]
        this.pendingMessages = []
        for (const msg of queued) {
          this._publishMessage(msg)
        }

        callbacks.onConnected?.()
      },

      onStompError: (frame) => {
        console.error('[WS] STOMP error:', frame)
      },

      onDisconnect: () => {
        console.log('[WS] STOMP disconnected')
      },
    })

    this.client.activate()
  }

  subscribeToGroup(groupId: number) {
    this.subscribedGroups.add(groupId)
    if (this.client?.connected) {
      this._subscribeGroup(groupId)
    }
  }

  unsubscribeFromGroup(groupId: number) {
    this.subscribedGroups.delete(groupId)
  }

  private _subscribeGroup(groupId: number) {
    this.client?.subscribe(`/topic/group/${groupId}`, (frame) => {
      const data = JSON.parse(frame.body)
      if (data?.type && data?.payload) {
        this.onMessageEventCb?.(data.type, data.payload)
      } else {
        this.onMessageCb?.(data)
      }
    })

    this.client?.subscribe(`/topic/group/${groupId}/event`, (frame) => {
      const data = JSON.parse(frame.body)
      if (data?.type === 'MESSAGE_EDITED' || data?.type === 'MESSAGE_DELETED') {
        this.onMessageEventCb?.(data.type, data.payload)
      } else {
        this.onGroupEventCb?.(groupId, data as GroupEvent)
      }
    })
  }

  /** Send message — if not connected then queue, flush when connected */
  sendMessage(payload: QueuedMessage) {
    if (this.client?.connected) {
      this._publishMessage(payload)
    } else {
      console.warn('[WS] Not connected yet — queuing message until connected')
      this.pendingMessages.push(payload)
    }
  }

  private _publishMessage(payload: QueuedMessage) {
    this.client?.publish({
      destination: '/app/chat.send',
      body: JSON.stringify(payload),
    })
  }

  disconnect() {
    this.pendingMessages = []
    this.client?.deactivate()
    this.client = null
    this.subscribedGroups.clear()
  }

  isConnected(): boolean {
    return this.client?.connected ?? false
  }
}

// Singleton
export const chatWs = new ChatWebSocketService()

export function connectNotificationSocket(onMessage: (data: Notification) => void) {
  chatWs.connect({ onNotification: onMessage })
}
export function disconnectNotificationSocket() {
  chatWs.disconnect()
}
