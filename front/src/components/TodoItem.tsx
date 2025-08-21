import React from 'react';
import { Todo } from '../types/todo';

interface TodoItemProps {
	todo: Todo;
	onToggleComplete: (id: number, completed: boolean) => void;
	onDelete: (id: number) => void;
	isLoading?: boolean;
}

const TodoItem: React.FC<TodoItemProps> = ({
	todo,
	onToggleComplete,
	onDelete,
	isLoading = false
}) => {
	const handleToggleComplete = () => {
		onToggleComplete(todo.id, !todo.completed);
	};

	const handleDelete = () => {
		if (window.confirm('确定要删除这个待办事项吗？')) {
			onDelete(todo.id);
		}
	};

	return (
		<li className={`todo-item ${todo.completed ? 'completed' : ''}`}>
			<div className="todo-content">
				<input
					type="checkbox"
					className="todo-checkbox"
					checked={todo.completed}
					onChange={handleToggleComplete}
					disabled={isLoading}
				/>
				<div className="todo-texts">
					<span className="todo-title">{todo.title}</span>
					{todo.description && (
						<div className="todo-description">{todo.description}</div>
					)}
				</div>
			</div>
			<div className="todo-actions">
				<button
					className="action-button complete-button"
					onClick={handleToggleComplete}
					disabled={isLoading}
					title={todo.completed ? '标记为未完成' : '标记为完成'}
				>
					{todo.completed ? '取消完成' : '完成'}
				</button>
				<button
					className="action-button delete-button"
					onClick={handleDelete}
					disabled={isLoading}
					title="删除"
				>
					删除
				</button>
			</div>
		</li>
	);
};

export default TodoItem; 