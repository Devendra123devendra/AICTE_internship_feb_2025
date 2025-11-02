export interface User {
  id: number;
  username: string;
  email: string;
  role: 'USER' | 'SUPPORT_AGENT' | 'ADMIN';
  enabled: boolean;
}

export interface AuthResponse {
  token: string;
  type: string;
  id: number;
  username: string;
  email: string;
  role: string;
}

export interface Ticket {
  id: number;
  subject: string;
  description: string;
  status: 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED';
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';
  createdBy: User;
  assignedTo?: User;
  createdAt: string;
  updatedAt: string;
  commentsCount: number;
  attachmentsCount: number;
  rating?: Rating;
}

export interface Comment {
  id: number;
  content: string;
  user: User;
  createdAt: string;
}

export interface Attachment {
  id: number;
  filename: string;
  contentType: string;
  fileSize: number;
  uploadedBy: User;
  uploadedAt: string;
}

export interface Rating {
  id: number;
  rating: number;
  feedback?: string;
  user: User;
  createdAt: string;
}

export interface TicketRequest {
  subject: string;
  description: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';
  assignedToId?: number;
}
