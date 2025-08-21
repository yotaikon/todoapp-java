import React, { useState } from 'react';

interface TodoFormProps {
	onAddTodo: (title: string, description?: string) => void;
	isLoading?: boolean;
}

const TodoForm: React.FC<TodoFormProps> = ({ onAddTodo, isLoading = false }) => {
	const [title, setTitle] = useState('');
	const [description, setDescription] = useState('');

	const handleSubmit = (e: React.FormEvent) => {
		e.preventDefault();
		if (title.trim()) {
			onAddTodo(title.trim(), description.trim() || undefined);
			setTitle('');
			setDescription('');
		}
	};

	const handleKeyPress = (e: React.KeyboardEvent) => {
		if (e.key === 'Enter' && !e.shiftKey) {
			e.preventDefault();
			handleSubmit(e);
		}
	};

	return (
		<form className="todo-form" onSubmit={handleSubmit}>
			<input
				type="text"
				className="todo-input"
				placeholder="输入新的待办事项..."
				value={title}
				onChange={(e) => setTitle(e.target.value)}
				onKeyPress={handleKeyPress}
				disabled={isLoading}
				maxLength={200}
			/>
			<textarea
				className="todo-textarea"
				placeholder="输入描述（可选）..."
				value={description}
				onChange={(e) => setDescription(e.target.value)}
				rows={3}
				disabled={isLoading}
				maxLength={2000}
			/>
			<button
				type="submit"
				className="add-button"
				disabled={!title.trim() || isLoading}
			>
				{isLoading ? '添加中...' : '添加'}
			</button>
		</form>
	);
};

export default TodoForm; 