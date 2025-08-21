import React from 'react';
import { Todo, FilterStatus } from '../types/todo';
import TodoItem from './TodoItem';

interface TodoListProps {
  todos: Todo[];
  filterStatus: FilterStatus;
  onToggleComplete: (id: number, completed: boolean) => void;
  onDelete: (id: number) => void;
  onFilterChange: (status: FilterStatus) => void;
  onDeleteCompleted: () => void;
  onDeleteAll: () => void;
  isLoading?: boolean;
}

const TodoList: React.FC<TodoListProps> = ({
  todos,
  filterStatus,
  onToggleComplete,
  onDelete,
  onFilterChange,
  onDeleteCompleted,
  onDeleteAll,
  isLoading = false
}) => {
  const completedCount = todos.filter(todo => todo.completed).length;
  const pendingCount = todos.filter(todo => !todo.completed).length;
  const totalCount = todos.length;

  const filteredTodos = todos.filter(todo => {
    if (filterStatus === 'completed') return todo.completed;
    if (filterStatus === 'pending') return !todo.completed;
    return true;
  });

  const renderEmptyState = () => {
    if (isLoading) {
      return (
        <div className="loading">
          <div className="loading-spinner"></div>
          加载中...
        </div>
      );
    }

    if (totalCount === 0) {
      return (
        <div className="empty-state">
          <div className="empty-state-icon">📝</div>
          <div className="empty-state-text">暂无待办事项</div>
          <div className="empty-state-subtext">添加你的第一个待办事项吧！</div>
        </div>
      );
    }

    if (filteredTodos.length === 0) {
      return (
        <div className="empty-state">
          <div className="empty-state-icon">🔍</div>
          <div className="empty-state-text">没有找到符合条件的待办事项</div>
          <div className="empty-state-subtext">尝试切换筛选条件</div>
        </div>
      );
    }

    return null;
  };

  return (
    <div>
      {/* 统计信息 */}
      <div className="stats">
        <div className="stat-item">
          <span>总计:</span>
          <span className="stat-number">{totalCount}</span>
        </div>
        <div className="stat-item">
          <span>已完成:</span>
          <span className="stat-number">{completedCount}</span>
        </div>
        <div className="stat-item">
          <span>未完成:</span>
          <span className="stat-number">{pendingCount}</span>
        </div>
      </div>

      {/* 筛选和批量操作 */}
      <div className="filter-section">
        <div className="filter-buttons">
          <button
            className={`filter-button ${filterStatus === 'all' ? 'active' : ''}`}
            onClick={() => onFilterChange('all')}
          >
            全部
          </button>
          <button
            className={`filter-button ${filterStatus === 'pending' ? 'active' : ''}`}
            onClick={() => onFilterChange('pending')}
          >
            未完成
          </button>
          <button
            className={`filter-button ${filterStatus === 'completed' ? 'active' : ''}`}
            onClick={() => onFilterChange('completed')}
          >
            已完成
          </button>
        </div>
        
        <div className="bulk-actions">
          {completedCount > 0 && (
            <button
              className="bulk-button"
              onClick={onDeleteCompleted}
              disabled={isLoading}
            >
              清除已完成
            </button>
          )}
          {totalCount > 0 && (
            <button
              className="bulk-button clear-all"
              onClick={onDeleteAll}
              disabled={isLoading}
            >
              清除全部
            </button>
          )}
        </div>
      </div>

      {/* 待办事项列表 */}
      {renderEmptyState() || (
        <ul className="todo-list">
          {filteredTodos.map(todo => (
            <TodoItem
              key={todo.id}
              todo={todo}
              onToggleComplete={onToggleComplete}
              onDelete={onDelete}
              isLoading={isLoading}
            />
          ))}
        </ul>
      )}
    </div>
  );
};

export default TodoList; 