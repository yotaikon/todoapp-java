import React, { useState } from 'react';
import { TodoApiService } from '../services/api';

const ConnectionTest: React.FC = () => {
  const [testResult, setTestResult] = useState<string>('');
  const [isLoading, setIsLoading] = useState(false);

  const testBackendConnection = async () => {
    setIsLoading(true);
    setTestResult('');
    
    try {
      // 测试健康检查
      const healthResponse = await fetch('http://localhost:8000/health');
      const healthData = await healthResponse.json();
      
      if (healthResponse.ok) {
        setTestResult(`✅ 后端健康检查成功: ${JSON.stringify(healthData, null, 2)}`);
      } else {
        setTestResult(`❌ 后端健康检查失败: ${healthResponse.status}`);
      }
    } catch (error) {
      setTestResult(`❌ 后端连接失败: ${error}`);
    } finally {
      setIsLoading(false);
    }
  };

  const testApiConnection = async () => {
    setIsLoading(true);
    setTestResult('');
    
    try {
      // 测试API连接
      const response = await TodoApiService.getTodos();
      setTestResult(`✅ API连接成功: ${JSON.stringify(response, null, 2)}`);
    } catch (error) {
      setTestResult(`❌ API连接失败: ${error}`);
    } finally {
      setIsLoading(false);
    }
  };

  const testCreateTodo = async () => {
    setIsLoading(true);
    setTestResult('');
    
    try {
      // 测试创建待办事项
      const response = await TodoApiService.createTodo({
        title: '测试待办事项',
        description: '这是一个测试',
        priority: 1
      });
      setTestResult(`✅ 创建待办事项成功: ${JSON.stringify(response, null, 2)}`);
    } catch (error) {
      setTestResult(`❌ 创建待办事项失败: ${error}`);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="connection-test">
      <h2>🔗 前后端连接测试</h2>
      
      <div className="test-buttons">
        <button 
          onClick={testBackendConnection} 
          disabled={isLoading}
          className="test-btn"
        >
          测试后端连接
        </button>
        
        <button 
          onClick={testApiConnection} 
          disabled={isLoading}
          className="test-btn"
        >
          测试API连接
        </button>
        
        <button 
          onClick={testCreateTodo} 
          disabled={isLoading}
          className="test-btn"
        >
          测试创建待办事项
        </button>
      </div>
      
      {isLoading && <div className="loading">测试中...</div>}
      
      {testResult && (
        <div className="test-result">
          <h3>测试结果:</h3>
          <pre>{testResult}</pre>
        </div>
      )}
      
      <div className="connection-info">
        <h3>连接信息:</h3>
        <ul>
          <li><strong>前端地址:</strong> http://localhost:3000</li>
          <li><strong>后端地址:</strong> http://localhost:8000</li>
          <li><strong>API路径:</strong> /api/v1/todos</li>
          <li><strong>代理配置:</strong> /api/v1 → http://localhost:8000</li>
        </ul>
      </div>
    </div>
  );
};

export default ConnectionTest;
