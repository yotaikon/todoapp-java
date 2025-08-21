# 待办事项应用 - 前端

## 📋 项目简介

这是一个基于 React 18 + TypeScript + Vite 的现代化待办事项管理前端应用，提供美观的用户界面和流畅的用户体验。

## 🚀 技术栈

- **React**: 18.2.0
- **TypeScript**: 5.2.2
- **Vite**: 5.0.8
- **Axios**: 1.6.0
- **CSS3**: 现代响应式设计

## 📁 项目结构

```
front/
├── src/
│   ├── components/
│   │   ├── TodoForm.tsx      # 添加待办事项表单
│   │   ├── TodoItem.tsx      # 单个待办事项组件
│   │   └── TodoList.tsx      # 待办事项列表组件
│   ├── services/
│   │   └── api.ts           # API服务
│   ├── styles/
│   │   └── App.css          # 主样式文件
│   ├── types/
│   │   └── todo.ts          # TypeScript类型定义
│   ├── App.tsx              # 主应用组件
│   └── main.tsx             # 应用入口
├── public/
├── package.json             # 项目依赖
├── vite.config.ts           # Vite配置
├── tsconfig.json            # TypeScript配置
└── README.md               # 项目文档
```

## 🛠️ 安装和运行

### 1. 环境要求

- **Node.js**: 16.0 或更高版本
- **npm**: 8.0 或更高版本

### 2. 安装依赖

```bash
cd front
npm install
```

### 3. 启动开发服务器

```bash
npm run dev
```

### 4. 构建生产版本

```bash
npm run build
```

### 5. 预览生产版本

```bash
npm run preview
```

## 🌐 访问应用

- **开发环境**: http://localhost:3000
- **API代理**: 自动代理到 http://localhost:8000

## ✨ 功能特性

### 🎯 核心功能
- ✅ **添加待办事项**: 输入框 + 添加按钮
- ✅ **标记完成/取消**: 复选框切换状态
- ✅ **删除单个**: 删除按钮确认删除
- ✅ **筛选功能**: 全部/未完成/已完成
- ✅ **批量删除**: 清除已完成/清除全部
- ✅ **实时统计**: 显示总数、已完成、未完成

### 🎨 用户体验
- ✅ **现代UI设计**: 渐变背景、圆角卡片、阴影效果
- ✅ **响应式布局**: 适配桌面和移动设备
- ✅ **动画效果**: 滑入动画、悬停效果、按钮反馈
- ✅ **加载状态**: 加载动画、禁用状态
- ✅ **错误处理**: 错误提示、网络错误处理
- ✅ **确认对话框**: 删除操作确认

### 🔧 技术特性
- ✅ **TypeScript**: 完整的类型安全
- ✅ **组件化**: 可复用的React组件
- ✅ **状态管理**: React Hooks状态管理
- ✅ **API集成**: Axios HTTP客户端
- ✅ **代理配置**: 开发环境API代理
- ✅ **热重载**: 开发环境快速刷新

## 📱 界面预览

### 主要界面元素
1. **标题栏**: 应用标题和图标
2. **输入表单**: 添加新待办事项
3. **统计信息**: 显示总数、已完成、未完成
4. **筛选按钮**: 全部/未完成/已完成
5. **批量操作**: 清除已完成/清除全部
6. **待办列表**: 显示所有待办事项
7. **操作按钮**: 完成/删除按钮

### 响应式设计
- **桌面端**: 最大宽度800px，居中显示
- **移动端**: 自适应布局，垂直排列
- **平板端**: 中等屏幕优化布局

## 🔗 API集成

### 后端接口对接
前端通过 `TodoApiService` 类与后端API进行通信：

```typescript
// 获取待办事项列表
TodoApiService.getTodos(status?: FilterStatus)

// 创建待办事项
TodoApiService.createTodo(todo: TodoCreate)

// 更新待办事项
TodoApiService.updateTodo(id: number, todo: TodoUpdate)

// 删除单个待办事项
TodoApiService.deleteTodo(id: number)

// 批量删除已完成的
TodoApiService.deleteCompletedTodos()

// 删除所有待办事项
TodoApiService.deleteAllTodos()
```

### 代理配置
开发环境通过 Vite 代理配置自动转发API请求：

```typescript
// vite.config.ts
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8000',
      changeOrigin: true
    }
  }
}
```

## 🎨 样式设计

### 设计理念
- **现代简洁**: 清晰的视觉层次
- **用户友好**: 直观的操作反馈
- **响应式**: 适配各种设备尺寸
- **可访问性**: 良好的键盘导航支持

### 颜色方案
- **主色调**: 蓝紫色渐变 (#667eea → #764ba2)
- **成功色**: 绿色 (#51cf66)
- **危险色**: 红色 (#ff6b6b)
- **警告色**: 橙色 (#ff8e53)
- **中性色**: 灰色系 (#f8f9fa, #e1e5e9, #868e96)

### 动画效果
- **滑入动画**: 新项目添加时的动画
- **悬停效果**: 按钮和列表项的交互反馈
- **加载动画**: 数据加载时的旋转动画
- **过渡效果**: 状态变化时的平滑过渡

## 🔧 开发指南

### 添加新组件
1. 在 `src/components/` 目录下创建新组件
2. 使用 TypeScript 定义组件接口
3. 添加相应的样式
4. 在主应用中引入使用

### 修改样式
- 主样式文件: `src/styles/App.css`
- 支持CSS3现代特性
- 响应式设计使用媒体查询
- 动画使用CSS keyframes

### 添加新功能
1. 在 `src/types/` 中定义类型
2. 在 `src/services/` 中添加API调用
3. 在组件中实现UI逻辑
4. 更新主应用状态管理

## 🚀 部署说明

### 开发环境
```bash
npm run dev
```

### 生产环境
```bash
npm run build
npm run preview
```

### 静态部署
构建后的文件位于 `dist/` 目录，可部署到任何静态文件服务器。

## 🧪 测试

### 运行代码检查
```bash
npm run lint
```

### 类型检查
```bash
npx tsc --noEmit
```

## 📝 开发注意事项

1. **TypeScript**: 确保所有组件都有正确的类型定义
2. **组件化**: 保持组件的单一职责原则
3. **错误处理**: 所有API调用都要有错误处理
4. **用户体验**: 提供加载状态和错误反馈
5. **响应式**: 确保在不同设备上都有良好的体验

## 🤝 贡献指南

1. Fork 项目
2. 创建功能分支
3. 提交更改
4. 推送到分支
5. 创建 Pull Request

## 📄 许可证

MIT License

## 📞 支持

如有问题，请提交 Issue 或联系开发团队。

---

**版本**: 1.0.0  
**最后更新**: 2024-01-01 