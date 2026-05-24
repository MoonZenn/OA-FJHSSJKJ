[DEBUG] replies called, parentId=1
Creating a new SqlSession
SqlSession [org.apache.ibatis.session.defaults.DefaultSqlSession@684baf9c] was not registered for synchronization because synchronization is not active
JDBC Connection [HikariProxyConnection@1613674673 wrapping com.mysql.cj.jdbc.ConnectionImpl@77dfd044] will not be managed by Spring
==>  Preparing: SELECT id,projectId,userId,content,title,parentId,createTime FROM projectmessage WHERE (parentId = ?) ORDER BY createTime ASC
==> Parameters: 1(Integer)
<==    Columns: id, projectId, userId, content, title, parentId, createTime
<==        Row: 2, 1, 1, <<BLOB>>, null, 1, 2026-05-17 16:55:55
<==        Row: 3, 1, 1, <<BLOB>>, null, 1, 2026-05-17 16:56:02
<==        Row: 4, 1, 7, <<BLOB>>, null, 1, 2026-05-17 17:08:27
<==      Total: 3
Closing non transactional SqlSession [org.apache.ibatis.session.defaults.DefaultSqlSession@684baf9c]
Creating a new SqlSession
SqlSession [org.apache.ibatis.session.defaults.DefaultSqlSession@1bd9b96e] was not registered for synchronization because synchronization is not active
JDBC Connection [HikariProxyConnection@777765574 wrapping com.mysql.cj.jdbc.ConnectionImpl@77dfd044] will not be managed by Spring
==>  Preparing: SELECT id,projectId,userId,content,title,parentId,createTime FROM projectmessage WHERE (parentId = ?) ORDER BY createTime ASC
==> Parameters: 2(Integer)
<==      Total: 0
Closing non transactional SqlSession [org.apache.ibatis.session.defaults.DefaultSqlSession@1bd9b96e]
Creating a new SqlSession
SqlSession [org.apache.ibatis.session.defaults.DefaultSqlSession@5e9008ab] was not registered for synchronization because synchronization is not active
JDBC Connection [HikariProxyConnection@139778270 wrapping com.mysql.cj.jdbc.ConnectionImpl@77dfd044] will not be managed by Spring
==>  Preparing: SELECT id,projectId,userId,content,title,parentId,createTime FROM projectmessage WHERE (parentId = ?) ORDER BY createTime ASC
==> Parameters: 3(Integer)
<==      Total: 0
Closing non transactional SqlSession [org.apache.ibatis.session.defaults.DefaultSqlSession@5e9008ab]
Creating a new SqlSession
SqlSession [org.apache.ibatis.session.defaults.DefaultSqlSession@6b3b440d] was not registered for synchronization because synchronization is not active
JDBC Connection [HikariProxyConnection@892394641 wrapping com.mysql.cj.jdbc.ConnectionImpl@77dfd044] will not be managed by Spring
==>  Preparing: SELECT id,projectId,userId,content,title,parentId,createTime FROM projectmessage WHERE (parentId = ?) ORDER BY createTime ASC
==> Parameters: 4(Integer)
<==      Total: 0
Closing non transactional SqlSession [org.apache.ibatis.session.defaults.DefaultSqlSession@6b3b440d]
[DEBUG] collectReplies result size=3
[DEBUG] reply: id=2 parentId=1 content=的测试
[DEBUG] reply: id=3 parentId=1 content=11111
[DEBUG] reply: id=4 parentId=1 content=111
Creating a new SqlSession
SqlSession [org.apache.ibatis.session.defaults.DefaultSqlSession@28e1cb26] was not registered for synchronization because synchronization is not active
JDBC Connection [HikariProxyConnection@432793883 wrapping com.mysql.cj.jdbc.ConnectionImpl@77dfd044] will not be managed by Spring
==>  Preparing: SELECT id,username,password,name,avatar,phone,email,deptId,status,createTime,updateTime FROM sysuser WHERE id IN ( ? , ? )
==> Parameters: 1(Integer), 7(Integer)
<==    Columns: id, username, password, name, avatar, phone, email, deptId, status, createTime, updateTime
<==        Row: 1, admin, 123456, 系统管理员, , 13800000001, admin@company.com, 1, 1, 2026-05-14 11:08:17, 2026-05-14 11:46:41
<==        Row: 7, sun, 123456, 孙设计师, , 13800000007, sun@company.com, 1, 1, 2026-05-14 12:00:00, 2026-05-14 12:00:00
<==      Total: 2
Closing non transactional SqlSession [org.apache.ibatis.session.defaults.DefaultSqlSession@28e1cb26]
Creating a new SqlSession
SqlSession [org.apache.ibatis.session.defaults.DefaultSqlSession@525e9d1b] was not registered for synchronization because synchronization is not active
JDBC Connection [HikariProxyConnection@1950405773 wrapping com.mysql.cj.jdbc.ConnectionImpl@77dfd044] will not be managed by Spring
==>  Preparing: SELECT id,messageId,fileName,fileUrl,fileSize,createTime FROM messagefile WHERE (messageId IN (?,?,?))
==> Parameters: 2(Integer), 3(Integer), 4(Integer)
<==      Total: 0
Closing non transactional SqlSession [org.apache.ibatis.session.defaults.DefaultSqlSession@525e9d1b]
[DEBUG] enriched result size=3

index.js??clonedRuleSet-40.use[0]!./node_modules/@vue/vue-loader-v15/lib/index.js??vue-loader-options!./src/views/project/Communication.vue?vue&type=script&lang=js:257 [DEBUG] selectDiscussion, discussionId: 1
request.js:10 API请求: GET /api/project/message/replies/1 undefined
request.js:25 API响应: /api/project/message/replies/1 {code: 0, message: '操作成功', data: Array(3)}
index.js??clonedRuleSet-40.use[0]!./node_modules/@vue/vue-loader-v15/lib/index.js??vue-loader-options!./src/views/project/Communication.vue?vue&type=script&lang=js:263 [DEBUG] getDiscussionReplies res: {"code":0,"message":"操作成功","data":[{"createTime":"2026-05-17T16:55:55","files":[],"id":2,"userName":"系统管理员","title":null,"projectId":1,"userId":1,"content":"的测试","parentId":1},{"createTime":"2026-05-17T16:56:02","files":[],"id":3,"userName":"系统管理员","title":null,"projectId":1,"userId":1,"content":"11111","parentId":1},{"createTime":"2026-05-17T17:08:27","files":[],"id":4,"userName":"孙设计师","title":null,"projectId":1,"userId":7,"content":"111","parentId":1}]}
index.js??clonedRuleSet-40.use[0]!./node_modules/@vue/vue-loader-v15/lib/index.js??vue-loader-options!./src/views/project/Communication.vue?vue&type=script&lang=js:266 [DEBUG] replies count: 3 topLevelReplies count: 3
index.js??clonedRuleSet-40.use[0]!./node_modules/@vue/vue-loader-v15/lib/index.js??vue-loader-options!./src/views/project/Communication.vue?vue&type=script&lang=js:268 [DEBUG] first reply: {"createTime":"2026-05-17T16:55:55","files":[],"id":2,"userName":"系统管理员","title":null,"projectId":1,"userId":1,"content":"的测试","parentId":1}
vue.runtime.esm.js:4667 [Vue warn]: You are using the runtime-only build of Vue where the template compiler is not available. Either pre-compile the templates into render functions, or use the compiler-included build.

found in

---> <ReplyItem>
<ProjectCommunication> at src/views/project/Communication.vue
<RouterViewWrapper> at src/components/layout/RouterViewWrapper.vue
<MainLayout> at src/components/layout/MainLayout.vue
<App> at src/App.vue
<Root>
warn @ vue.runtime.esm.js:4667
mountComponent @ vue.runtime.esm.js:3928
Vue.$mount @ vue.runtime.esm.js:8508
init @ vue.runtime.esm.js:4462
createComponent @ vue.runtime.esm.js:6449
createElm @ vue.runtime.esm.js:6411
createChildren @ vue.runtime.esm.js:6520
createElm @ vue.runtime.esm.js:6428
updateChildren @ vue.runtime.esm.js:6670
patchVnode @ vue.runtime.esm.js:6750
updateChildren @ vue.runtime.esm.js:6646
patchVnode @ vue.runtime.esm.js:6750
updateChildren @ vue.runtime.esm.js:6646
patchVnode @ vue.runtime.esm.js:6750
updateChildren @ vue.runtime.esm.js:6646
patchVnode @ vue.runtime.esm.js:6750
patch @ vue.runtime.esm.js:6896
Vue._update @ vue.runtime.esm.js:3857
updateComponent @ vue.runtime.esm.js:3954
Watcher.get @ vue.runtime.esm.js:3548
Watcher.run @ vue.runtime.esm.js:3619
flushSchedulerQueue @ vue.runtime.esm.js:4204
eval @ vue.runtime.esm.js:3261
flushCallbacks @ vue.runtime.esm.js:3189
Promise.then
timerFunc @ vue.runtime.esm.js:3214
nextTick @ vue.runtime.esm.js:3271
queueWatcher @ vue.runtime.esm.js:4286
Watcher.update @ vue.runtime.esm.js:3610
Dep.notify @ vue.runtime.esm.js:1002
reactiveSetter @ vue.runtime.esm.js:1217
proxySetter @ vue.runtime.esm.js:5327
eval @ index.js??clonedRuleSet-40.use[0]!./node_modules/@vue/vue-loader-v15/lib/index.js??vue-loader-options!./src/views/project/Communication.vue?vue&type=script&lang=js:265
eval @ regenerator.js:77
eval @ regeneratorDefine.js:17
asyncGeneratorStep @ asyncToGenerator.js:9
_next @ asyncToGenerator.js:23
Promise.then
asyncGeneratorStep @ asyncToGenerator.js:14
_next @ asyncToGenerator.js:23
eval @ asyncToGenerator.js:28
eval @ asyncToGenerator.js:20
selectDiscussion @ index.js??clonedRuleSet-40.use[0]!./node_modules/@vue/vue-loader-v15/lib/index.js??vue-loader-options!./src/views/project/Communication.vue?vue&type=script&lang=js:284
click @ index.js??clonedRuleSet-40.use[0]!./node_modules/@vue/vue-loader-v15/lib/loaders/templateLoader.js??ruleSet[1].rules[3]!./node_modules/@vue/vue-loader-v15/lib/index.js??vue-loader-options!./src/views/project/Communication.vue?vue&type=template&id=0d218cd4&scoped=true:83
invokeWithErrorHandling @ vue.runtime.esm.js:3142
invoker @ vue.runtime.esm.js:2031
original_1._wrapper @ vue.runtime.esm.js:7263
vue.runtime.esm.js:4667 [Vue warn]: You are using the runtime-only build of Vue where the template compiler is not available. Either pre-compile the templates into render functions, or use the compiler-included build.

found in

---> <ReplyItem>
<ProjectCommunication> at src/views/project/Communication.vue
<RouterViewWrapper> at src/components/layout/RouterViewWrapper.vue
<MainLayout> at src/components/layout/MainLayout.vue
<App> at src/App.vue
<Root>
warn @ vue.runtime.esm.js:4667
mountComponent @ vue.runtime.esm.js:3928
Vue.$mount @ vue.runtime.esm.js:8508
init @ vue.runtime.esm.js:4462
createComponent @ vue.runtime.esm.js:6449
createElm @ vue.runtime.esm.js:6411
createChildren @ vue.runtime.esm.js:6520
createElm @ vue.runtime.esm.js:6428
updateChildren @ vue.runtime.esm.js:6670
patchVnode @ vue.runtime.esm.js:6750
updateChildren @ vue.runtime.esm.js:6646
patchVnode @ vue.runtime.esm.js:6750
updateChildren @ vue.runtime.esm.js:6646
patchVnode @ vue.runtime.esm.js:6750
updateChildren @ vue.runtime.esm.js:6646
patchVnode @ vue.runtime.esm.js:6750
patch @ vue.runtime.esm.js:6896
Vue._update @ vue.runtime.esm.js:3857
updateComponent @ vue.runtime.esm.js:3954
Watcher.get @ vue.runtime.esm.js:3548
Watcher.run @ vue.runtime.esm.js:3619
flushSchedulerQueue @ vue.runtime.esm.js:4204
eval @ vue.runtime.esm.js:3261
flushCallbacks @ vue.runtime.esm.js:3189
Promise.then
timerFunc @ vue.runtime.esm.js:3214
nextTick @ vue.runtime.esm.js:3271
queueWatcher @ vue.runtime.esm.js:4286
Watcher.update @ vue.runtime.esm.js:3610
Dep.notify @ vue.runtime.esm.js:1002
reactiveSetter @ vue.runtime.esm.js:1217
proxySetter @ vue.runtime.esm.js:5327
eval @ index.js??clonedRuleSet-40.use[0]!./node_modules/@vue/vue-loader-v15/lib/index.js??vue-loader-options!./src/views/project/Communication.vue?vue&type=script&lang=js:265
eval @ regenerator.js:77
eval @ regeneratorDefine.js:17
asyncGeneratorStep @ asyncToGenerator.js:9
_next @ asyncToGenerator.js:23
Promise.then
asyncGeneratorStep @ asyncToGenerator.js:14
_next @ asyncToGenerator.js:23
eval @ asyncToGenerator.js:28
eval @ asyncToGenerator.js:20
selectDiscussion @ index.js??clonedRuleSet-40.use[0]!./node_modules/@vue/vue-loader-v15/lib/index.js??vue-loader-options!./src/views/project/Communication.vue?vue&type=script&lang=js:284
click @ index.js??clonedRuleSet-40.use[0]!./node_modules/@vue/vue-loader-v15/lib/loaders/templateLoader.js??ruleSet[1].rules[3]!./node_modules/@vue/vue-loader-v15/lib/index.js??vue-loader-options!./src/views/project/Communication.vue?vue&type=template&id=0d218cd4&scoped=true:83
invokeWithErrorHandling @ vue.runtime.esm.js:3142
invoker @ vue.runtime.esm.js:2031
original_1._wrapper @ vue.runtime.esm.js:7263
vue.runtime.esm.js:4667 [Vue warn]: You are using the runtime-only build of Vue where the template compiler is not available. Either pre-compile the templates into render functions, or use the compiler-included build.

found in

---> <ReplyItem>
<ProjectCommunication> at src/views/project/Communication.vue
<RouterViewWrapper> at src/components/layout/RouterViewWrapper.vue
<MainLayout> at src/components/layout/MainLayout.vue
<App> at src/App.vue
<Root>
warn @ vue.runtime.esm.js:4667
mountComponent @ vue.runtime.esm.js:3928
Vue.$mount @ vue.runtime.esm.js:8508
init @ vue.runtime.esm.js:4462
createComponent @ vue.runtime.esm.js:6449
createElm @ vue.runtime.esm.js:6411
createChildren @ vue.runtime.esm.js:6520
createElm @ vue.runtime.esm.js:6428
updateChildren @ vue.runtime.esm.js:6670
patchVnode @ vue.runtime.esm.js:6750
updateChildren @ vue.runtime.esm.js:6646
patchVnode @ vue.runtime.esm.js:6750
updateChildren @ vue.runtime.esm.js:6646
patchVnode @ vue.runtime.esm.js:6750
updateChildren @ vue.runtime.esm.js:6646
patchVnode @ vue.runtime.esm.js:6750
patch @ vue.runtime.esm.js:6896
Vue._update @ vue.runtime.esm.js:3857
updateComponent @ vue.runtime.esm.js:3954
Watcher.get @ vue.runtime.esm.js:3548
Watcher.run @ vue.runtime.esm.js:3619
flushSchedulerQueue @ vue.runtime.esm.js:4204
eval @ vue.runtime.esm.js:3261
flushCallbacks @ vue.runtime.esm.js:3189
Promise.then
timerFunc @ vue.runtime.esm.js:3214
nextTick @ vue.runtime.esm.js:3271
queueWatcher @ vue.runtime.esm.js:4286
Watcher.update @ vue.runtime.esm.js:3610
Dep.notify @ vue.runtime.esm.js:1002
reactiveSetter @ vue.runtime.esm.js:1217
proxySetter @ vue.runtime.esm.js:5327
eval @ index.js??clonedRuleSet-40.use[0]!./node_modules/@vue/vue-loader-v15/lib/index.js??vue-loader-options!./src/views/project/Communication.vue?vue&type=script&lang=js:265
eval @ regenerator.js:77
eval @ regeneratorDefine.js:17
asyncGeneratorStep @ asyncToGenerator.js:9
_next @ asyncToGenerator.js:23
Promise.then
asyncGeneratorStep @ asyncToGenerator.js:14
_next @ asyncToGenerator.js:23
eval @ asyncToGenerator.js:28
eval @ asyncToGenerator.js:20
selectDiscussion @ index.js??clonedRuleSet-40.use[0]!./node_modules/@vue/vue-loader-v15/lib/index.js??vue-loader-options!./src/views/project/Communication.vue?vue&type=script&lang=js:284
click @ index.js??clonedRuleSet-40.use[0]!./node_modules/@vue/vue-loader-v15/lib/loaders/templateLoader.js??ruleSet[1].rules[3]!./node_modules/@vue/vue-loader-v15/lib/index.js??vue-loader-options!./src/views/project/Communication.vue?vue&type=template&id=0d218cd4&scoped=true:83
invokeWithErrorHandling @ vue.runtime.esm.js:3142
invoker @ vue.runtime.esm.js:2031
original_1._wrapper @ vue.runtime.esm.js:7263
