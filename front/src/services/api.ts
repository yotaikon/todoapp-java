import axios from 'axios';
import { Todo, TodoCreate, TodoUpdate, ApiResponse, MessageResponse, FilterStatus } from '../types/todo';

// 创建axios实例
const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json',
  },
});

// API服务类
export class TodoApiService {
  // 获取待办事项列表
  static async getTodos(completed?: boolean, limit: number = 100, offset: number = 0): Promise<ApiResponse<any>> {
    const params: any = { limit, offset };
    if (completed !== undefined) {
      params.completed = completed;
    }
    const response = await api.get('/todos', { params });
    return response.data;
  }

  // 创建待办事项
  static async createTodo(todo: TodoCreate): Promise<ApiResponse<Todo>> {
    const response = await api.post('/todos', todo);
    return response.data;
  }

  // 更新待办事项
  static async updateTodo(id: number, todo: TodoUpdate): Promise<ApiResponse<Todo>> {
    const response = await api.put(`/todos/${id}`, todo);
    return response.data;
  }

  // 删除单个待办事项
  static async deleteTodo(id: number): Promise<MessageResponse> {
    const response = await api.delete(`/todos/${id}`);
    return response.data;
  }

  // 切换待办事项完成状态
  static async toggleTodoStatus(id: number): Promise<ApiResponse<Todo>> {
    const response = await api.patch(`/todos/${id}/toggle`);
    return response.data;
  }

  // 批量删除已完成的待办事项
  static async deleteCompletedTodos(): Promise<MessageResponse> {
    const response = await api.delete('/todos/completed');
    return response.data;
  }

  // 删除所有待办事项
  static async deleteAllTodos(): Promise<MessageResponse> {
    const response = await api.delete('/todos/all');
    return response.data;
  }
}

export default api; 