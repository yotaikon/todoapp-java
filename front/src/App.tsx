import React, { useState, useEffect } from 'react';
import { Todo, FilterStatus } from './types/todo';
import { TodoApiService } from './services/api';
import TodoForm from './components/TodoForm';
import TodoList from './components/TodoList';
import ErrorDisplay from './components/ErrorDisplay';
import ConnectionTest from './components/ConnectionTest';
import './styles/App.css';
import './styles/ConnectionTest.css';

const App: React.FC = () => {
  const [todos, setTodos] = useState<Todo[]>([]);
  const [filterStatus, setFilterStatus] = useState<FilterStatus>('all');
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // 加载待办事项
  const loadTodos = async () => {
    try {
      setIsLoading(true);
      setError(null);
      const response = await TodoApiService.getTodos();
      if (response.code === 200) {
        setTodos(response.data.content || []);
      } else {
        setError('加载待办事项失败');
      }
    } catch (err) {
      console.error('加载待办事项错误:', err);
      setError('网络错误，请检查后端服务是否运行');
    } finally {
      setIsLoading(false);
    }
  };

  // 添加待办事项（支持描述）
  const handleAddTodo = async (title: string, description?: string) => {
    try {
      setIsLoading(true);
      setError(null);
      const response = await TodoApiService.createTodo({ title, description });
      if (response.code === 201) {
        setTodos(prev => [response.data, ...prev]);
      } else {
        setError('添加待办事项失败');
      }
    } catch (err) {
      console.error('添加待办事项错误:', err);
      setError('添加失败，请重试');
    } finally {
      setIsLoading(false);
    }
  };

  // 切换完成状态
  const handleToggleComplete = async (id: number) => {
    try {
      setIsLoading(true);
      setError(null);
      const response = await TodoApiService.toggleTodoStatus(id);
      if (response.code === 200) {
        setTodos(prev => 
          prev.map(todo => 
            todo.id === id ? { ...todo, completed: !todo.completed } : todo
          )
        );
      } else {
        setError('切换待办事项状态失败');
      }
    } catch (err) {
      console.error('切换待办事项状态错误:', err);
      setError('切换失败，请重试');
    } finally {
      setIsLoading(false);
    }
  };

  // 删除单个待办事项
  const handleDeleteTodo = async (id: number) => {
    try {
      setIsLoading(true);
      setError(null);
      const response = await TodoApiService.deleteTodo(id);
      if (response.code === 200) {
        setTodos(prev => prev.filter(todo => todo.id !== id));
      } else {
        setError('删除待办事项失败');
      }
    } catch (err) {
      console.error('删除待办事项错误:', err);
      setError('删除失败，请重试');
    } finally {
      setIsLoading(false);
    }
  };

  // 删除已完成的待办事项
  const handleDeleteCompleted = async () => {
    if (!window.confirm('确定要删除所有已完成的待办事项吗？')) {
      return;
    }

    try {
      setIsLoading(true);
      setError(null);
      const response = await TodoApiService.deleteCompletedTodos();
      if (response.code === 200) {
        setTodos(prev => prev.filter(todo => !todo.completed));
      } else {
        setError('删除已完成的待办事项失败');
      }
    } catch (err) {
      console.error('删除已完成的待办事项错误:', err);
      setError('删除失败，请重试');
    } finally {
      setIsLoading(false);
    }
  };

  // 删除所有待办事项
  const handleDeleteAll = async () => {
    if (!window.confirm('确定要删除所有待办事项吗？此操作不可撤销！')) {
      return;
    }

    try {
      setIsLoading(true);
      setError(null);
      const response = await TodoApiService.deleteAllTodos();
      if (response.code === 200) {
        setTodos([]);
      } else {
        setError('删除所有待办事项失败');
      }
    } catch (err) {
      console.error('删除所有待办事项错误:', err);
      setError('删除失败，请重试');
    } finally {
      setIsLoading(false);
    }
  };

  // 切换筛选状态
  const handleFilterChange = (status: FilterStatus) => {
    setFilterStatus(status);
  };

  // 清除错误信息
  const clearError = () => {
    setError(null);
  };

  // 组件挂载时加载数据
  useEffect(() => {
    loadTodos();
  }, []);

  return (
    <div className="app">
      <h1 className="app-title">📝 待办事项应用</h1>
      
      <div className="main-content">
        {/* 前后端连接测试 */}
        <ConnectionTest />

        {/* 错误提示 */}
        <ErrorDisplay error={error} onClear={clearError} />

        {/* 添加待办事项表单 */}
        <TodoForm onAddTodo={handleAddTodo} isLoading={isLoading} />

        {/* 待办事项列表 */}
        <TodoList
          todos={todos}
          filterStatus={filterStatus}
          onToggleComplete={handleToggleComplete}
          onDelete={handleDeleteTodo}
          onFilterChange={handleFilterChange}
          onDeleteCompleted={handleDeleteCompleted}
          onDeleteAll={handleDeleteAll}
          isLoading={isLoading}
        />
      </div>
    </div>
  );
};

export default App; 