<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">角色管理</h1>
      <div class="page-actions">
        <button class="layui-btn">+ 新增角色</button>
      </div>
    </div>

    <div class="layui-card">
      <div class="layui-card-body">
        <div class="layui-table-wrap">
          <table class="layui-table">
            <thead>
              <tr>
                <th>角色名称</th>
                <th>角色编码</th>
                <th>描述</th>
                <th>用户数量</th>
                <th>状态</th>
                <th>创建时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in roles" :key="item.id">
                <td>{{ item.name }}</td>
                <td>{{ item.code }}</td>
                <td>{{ item.description }}</td>
                <td>{{ item.userCount }}</td>
                <td><span class="layui-badge" :class="item.status === '启用' ? 'layui-badge-success' : 'layui-badge-default'">{{ item.status }}</span></td>
                <td>{{ item.createTime }}</td>
                <td><a class="text-primary">编辑</a><span class="text-muted"> | </span><a class="text-primary">权限配置</a></td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'RoleManagement',
  data() {
    return {
      roles: [
        { id: 1, name: '系统管理员', code: 'admin', description: '拥有系统所有权限', userCount: 1, status: '启用', createTime: '2024-01-01' },
        { id: 2, name: '部门主管', code: 'departmentmanager', description: '部门管理和项目审批权限', userCount: 1, status: '启用', createTime: '2024-01-05' },
        { id: 3, name: '项目经理', code: 'projectmanager', description: '项目管理权限', userCount: 1, status: '启用', createTime: '2024-02-01' },
        { id: 4, name: '普通员工', code: 'staff', description: '基本业务操作权限', userCount: 39, status: '启用', createTime: '2024-01-10' }
      ]
    }
  }
}
</script>
