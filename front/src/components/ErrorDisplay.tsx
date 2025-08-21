import React from 'react';

interface ErrorDisplayProps {
  error: string | null;
  onClear: () => void;
}

const ErrorDisplay: React.FC<ErrorDisplayProps> = ({ error, onClear }) => {
  if (!error) return null;

  return (
    <div className="error-display">
      <div className="error-content">
        <span className="error-icon">⚠️</span>
        <span className="error-message">{error}</span>
        <button className="error-close" onClick={onClear}>
          ✕
        </button>
      </div>
    </div>
  );
};

export default ErrorDisplay; 