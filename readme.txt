基于 LangGraph 多智能体协作的Al旅行规划系统
技术栈:Python、FastAPI、LangGraph/LangChain、Vue 3+TypeScript、高德地图JSAPI、MCP协议、Pydantic。
项目描述:面向自旅行规划场景,将其拆解为目的地解析、景点搜索、天气查询、酒店推荐、美食规划、图片补全、行程编排等子任务,通过12个专业化Agent在LangGraph 状态图DAG中协作完成,并以前后端分离架构交付交互式Web应用。
·多智能体编排:基于LangGraph StateGraph 构建 12节点DAG工作流,共享TypedDict状态与Pydantic契约协作,节点异
常无冲突累积,单点失败不阻断下游。
· MCP 协议实现:实现MCP SSE客户端,集成美食与票务两个外部MCP服务,懒连接+失败降级。
· LLM+规则混合生成:LLM生成行程JSON,ValidationAgent二次校验标准化,形成“创造+规则”双pass模式;Pydantic
validator 自动修正LLM输出中的字段不匹配。
·前端交互与导出:Vue 3+Ant Design Vue+高德地图,支持localStorage历史持久化、JSON/PNG/PDF导出。