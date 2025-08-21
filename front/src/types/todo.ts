// Todo项目类型定义
export interface Todo {
  id: number;
  title: string;
  description?: string;
  completed: boolean;
  priority: number;
  dueDate?: string;
  createdAt: string;
  updatedAt: string;
}

// 创建Todo的请求类型
export interface TodoCreate {
  title: string;
  description?: string;
  priority?: number;
  dueDate?: string;
}

// 更新Todo的请求类型
export interface TodoUpdate {
  title?: string;
  description?: string;
  completed?: boolean;
  priority?: number;
  dueDate?: string;
}

// API响应类型
export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
}

export interface MessageResponse {
  code: number;
  message: string;
  data?: any;
}

// 筛选状态类型
export type FilterStatus = 'all' | 'completed' | 'pending'; 