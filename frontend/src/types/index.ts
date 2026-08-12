// ============================================================
// Auth
// ============================================================
export interface LoginRequest {
  email: string
  password: string
}

export interface RegisterRequest {
  username: string
  email: string
  password: string
}

export interface GoogleAuthRequest {
  idToken: string
}

export interface LoginResponse {
  token: string
  userId: number
  username: string
  role: 'USER' | 'ADMIN' | 'AI'
}

// ============================================================
// User
// ============================================================
export interface User {
  userId: number
  username: string
  email: string
  avatarUrl?: string
  role: 'USER' | 'ADMIN' | 'AI'
  status: 'ACTIVE' | 'LOCKED' | 'INACTIVE'
  isOnline: boolean
  createdAt: string
}

// ============================================================
// Chat Room
// ============================================================
export type RoomType = 'PRIVATE' | 'GROUP'

export interface ChatRoom {
  roomId: number
  roomName: string | null
  roomType: RoomType
  createdBy: number
  createdAt: string
  members?: ChatRoomMember[]
  lastMessage?: Message
  unreadCount?: number
}

export interface ChatRoomMember {
  memberId: number
  roomId: number
  userId: number
  username: string
  avatarUrl?: string
  memberRole: 'MEMBER' | 'GROUP_ADMIN'
  isOnline: boolean
  joinedAt: string
}

// ============================================================
// Message
// ============================================================
export type MessageStatus = 'SENT' | 'DELIVERED' | 'READ'

export interface Message {
  messageId: number
  roomId: number
  chatType?: 'DIRECT' | 'GROUP'
  senderId: number
  senderUsername: string
  senderAvatarUrl?: string
  content: string | null        // null khi isDeleted = true
  status: MessageStatus
  isAiTriggered: boolean
  isDeleted: boolean
  editedAt?: string | null      // ISO string, null nếu chưa sửa
  sentAt: string
}

// ============================================================
// Notification
// ============================================================
export interface Notification {
  notificationId: number
  title: string
  content: string
  type: 'SYSTEM' | 'PERSONAL'
  isRead: boolean
  readAt?: string
  createdAt: string
}

// ============================================================
// Admin — User Management
// ============================================================
export interface AdminCreateUserRequest {
  username: string
  email: string
  password: string
  role: 'USER' | 'ADMIN'
}

export interface UpdateUserRequest {
  username: string
  role: 'USER' | 'ADMIN'
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  last: boolean
}

export interface UserSearchParams {
  keyword?: string
  status?: 'ACTIVE' | 'LOCKED' | 'INACTIVE' | ''
  role?: 'USER' | 'ADMIN' | 'AI' | ''
  page?: number
  size?: number
}

// ============================================================
// API Response
// ============================================================
export interface ApiError {
  message: string
  status?: number
}

// ============================================================
// Chat — Extra request/payload types
// ============================================================
export interface CreateGroupRequest {
  groupName: string
  memberIds: number[]
}

export interface GroupEvent {
  type: 'MEMBER_ADDED' | 'MEMBER_REMOVED' | 'MEMBER_LEFT' | 'OWNER_CHANGED'
  userId?: number
  username?: string
  newOwnerId?: number
  newOwnerUsername?: string
}

export interface OnlineStatusPayload {
  userId: number
  username: string
  online: boolean
}

export interface ContactUser {
  userId: number
  username: string
  email: string
  avatarUrl?: string
  isOnline: boolean
}

