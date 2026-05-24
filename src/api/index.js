import request from '@/utils/request'

export function login(data) {
  return request({
    url: '/api/system/login',
    method: 'post',
    data
  })
}

export function getUserInfo() {
  return request({
    url: '/api/system/info',
    method: 'get'
  })
}

export const getPersonalStats = () => request({ url: '/api/portal/personal-stats', method: 'get' })
export const getPersonalProjects = () => request({ url: '/api/portal/personal-projects', method: 'get' })
export const getPersonalTasks = () => request({ url: '/api/portal/personal-tasks', method: 'get' })
export const getCompletedTasks = () => request({ url: '/api/portal/completed-tasks', method: 'get' })
export const getActivities = () => request({ url: '/api/portal/activities', method: 'get' })

export const getDepartmentStats = () => request({ url: '/api/portal/department-stats', method: 'get' })
export const getDepartmentProjects = () => request({ url: '/api/portal/department-projects', method: 'get' })
export const getNotices = () => request({ url: '/api/announcement/unread', method: 'get' })

export const getAdminStats = () => request({ url: '/api/portal/admin-stats', method: 'get' })
export const getAdminProjects = () => request({ url: '/api/portal/admin-projects', method: 'get' })
export const getAdminDepartments = () => request({ url: '/api/portal/admin-departments', method: 'get' })

export const toggleTask = (taskId) => request({ url: `/api/portal/task/${taskId}/toggle`, method: 'put' })

export const addTask = (data) => request({ url: '/api/portal/task', method: 'post', data })

export const updateTask = (id, data) => request({ url: `/api/portal/task/${id}`, method: 'put', data })

export const deleteTask = (taskId) => request({ url: `/api/portal/task/${taskId}`, method: 'delete' })

export const getPaymentList = (params) => request({ url: '/api/payment/list', method: 'get', params })
export const getPaymentPage = (params) => request({ url: '/api/payment/page', method: 'get', params })
export const getPaymentDetail = (id) => request({ url: `/api/payment/${id}`, method: 'get' })
export const createPayment = (data) => request({ url: '/api/payment', method: 'post', data })
export const updatePayment = (id, data) => request({ url: `/api/payment`, method: 'put', data })
export const deletePayment = (id) => request({ url: `/api/payment/${id}`, method: 'delete' })
export const getPaymentSummaryByProject = () => request({ url: '/api/payment/summary-by-project', method: 'get' })
export const getPaymentProjectSummary = (projectId) => request({ url: `/api/payment/project-summary/${projectId}`, method: 'get' })

export const getCostStats = () => request({ url: '/api/cost/stat', method: 'get' })
export const getCostList = (params) => request({ url: '/api/cost/list', method: 'get', params })
export const getCostPage = (params) => request({ url: '/api/cost/page', method: 'get', params })
export const createCost = (data) => request({ url: '/api/cost', method: 'post', data })
export const updateCost = (id, data) => request({ url: '/api/cost', method: 'put', data: { id, ...data } })
export const deleteCost = (id) => request({ url: `/api/cost/${id}`, method: 'delete' })
export const getCostBudgetByType = (params) => request({ url: '/api/cost/budget-by-type', method: 'get', params })
export const getCostProjectBudgetSummary = (params) => request({ url: '/api/cost/project-budget-summary', method: 'get', params })

export const getBudgetList = (params) => request({ url: '/api/budget/list', method: 'get', params })
export const getBudgetPage = (params) => request({ url: '/api/budget/page', method: 'get', params })
export const getBudgetDetail = (id) => request({ url: `/api/budget/${id}`, method: 'get' })
export const createBudget = (data) => request({ url: '/api/budget', method: 'post', data })
export const updateBudget = (id, data) => request({ url: '/api/budget', method: 'put', data })
export const deleteBudget = (id) => request({ url: `/api/budget/${id}`, method: 'delete' })
export const submitBudget = (id) => request({ url: `/api/budget/${id}/submit`, method: 'post' })
export const approveBudget = (id, userRole) => request({ url: `/api/budget/${id}/approve`, method: 'post', params: { userRole } })
export const checkBudget = (params) => request({ url: '/api/budget/check', method: 'get', params })

export const getMeetingPage = (params) => request({ url: '/api/meeting/page', method: 'get', params })
export const getCompletedMeetings = () => request({ url: '/api/meeting/completed', method: 'get' })
export const getMonthActiveMeetings = (params) => request({ url: '/api/meeting/month-active', method: 'get', params })
export const getMeetingMonthStats = () => request({ url: '/api/meeting/month-stats', method: 'get' })
export const getMeetingDeptUsers = () => request({ url: '/api/meeting/dept-users', method: 'get' })
export const getProjectMembers = (params) => request({ url: '/api/project/member/list', method: 'get', params })
export const saveProjectMembers = (data) => request({ url: '/api/project/member/batch', method: 'post', data })
export const getMeetingById = (id) => request({ url: `/api/meeting/${id}`, method: 'get' })
export const addMeeting = (data) => request({ url: '/api/meeting', method: 'post', data })
export const updateMeeting = (data) => request({ url: '/api/meeting', method: 'put', data })
export const toggleMeetingComplete = (id) => request({ url: `/api/meeting/${id}/toggle-complete`, method: 'put' })
export const deleteMeeting = (id) => request({ url: `/api/meeting/${id}`, method: 'delete' })

export const getProjectList = (params) => request({ url: '/api/project/list', method: 'get', params })
export const getProjectPage = (params) => request({ url: '/api/project/page', method: 'get', params })
export const getProjectDetail = (id) => request({ url: `/api/project/${id}`, method: 'get' })
export const createProject = (data) => request({ url: '/api/project', method: 'post', data })
export const updateProject = (data) => request({ url: '/api/project', method: 'put', data })
export const deleteProject = (id) => request({ url: `/api/project/${id}`, method: 'delete' })
export const getProjectStats = () => request({ url: '/api/project/stat', method: 'get' })
export const getProjectStat = getProjectStats
export const getProjectBudgetSummary = (id) => request({ url: `/api/project/${id}/budget-summary`, method: 'get' })

export const getCustomerList = () => request({ url: '/api/customer/list', method: 'get' })
export const getCustomerPage = (params) => request({ url: '/api/customer/page', method: 'get', params })
export const getCustomerById = (id) => request({ url: `/api/customer/${id}`, method: 'get' })
export const createCustomer = (data) => request({ url: '/api/customer', method: 'post', data })
export const updateCustomer = (data) => request({ url: '/api/customer', method: 'put', data })
export const deleteCustomer = (id) => request({ url: `/api/customer/${id}`, method: 'delete' })

export const getDepartmentList = () => request({ url: '/api/department/list', method: 'get' })
export const getDepartmentPage = (params) => request({ url: '/api/department/page', method: 'get', params })
export const getDepartmentById = (id) => request({ url: `/api/department/${id}`, method: 'get' })
export const createDepartment = (data) => request({ url: '/api/department', method: 'post', data })
export const updateDepartment = (data) => request({ url: '/api/department', method: 'put', data })
export const deleteDepartment = (id) => request({ url: `/api/department/${id}`, method: 'delete' })

export const getDocumentList = (params) => request({ url: '/api/document/list', method: 'get', params })
export const getDocumentPage = (params) => request({ url: '/api/document/page', method: 'get', params })
export const getDocumentById = (id) => request({ url: `/api/document/${id}`, method: 'get' })
export const checkDocumentName = (params) => request({ url: '/api/document/check-name', method: 'get', params })
export const deleteDocument = (id) => request({ url: `/api/document/${id}`, method: 'delete' })

export const uploadDocument = (formData) => request({
  url: '/api/document/upload',
  method: 'post',
  data: formData,
  headers: { 'Content-Type': 'multipart/form-data' }
})

export const getDocumentCategoryList = () => request({ url: '/api/document/category/list', method: 'get' })
export const addDocumentCategory = (data) => request({ url: '/api/document/category', method: 'post', data })
export const updateDocumentCategory = (data) => request({ url: '/api/document/category', method: 'put', data })
export const deleteDocumentCategory = (id) => request({ url: `/api/document/category/${id}`, method: 'delete' })
export const getDocumentCategoryById = (id) => request({ url: `/api/document/category/${id}`, method: 'get' })

export const getRoleList = () => request({ url: '/api/system/role/list', method: 'get' })
export const getUserList = (params) => request({ url: '/api/system/user/list', method: 'get', params })
export const createUser = (data) => request({ url: '/api/system/user', method: 'post', data })
export const updateUser = (data) => request({ url: '/api/system/user', method: 'put', data })
export const deleteUser = (id) => request({ url: `/api/system/user/${id}`, method: 'delete' })
export const getUserById = (id) => request({ url: `/api/system/user/${id}`, method: 'get' })
export const updateDocument = (data) => request({ url: '/api/document', method: 'put', data })

export const getDiscussionList = (params) => request({ url: '/api/project/message/list', method: 'get', params })
export const getDiscussionReplies = (parentId) => request({ url: `/api/project/message/replies/${parentId}`, method: 'get' })
export const createDiscussion = (data) => request({ url: '/api/project/message', method: 'post', data })
export const deleteDiscussion = (id) => request({ url: `/api/project/message/${id}`, method: 'delete' })
export const uploadDiscussionFile = (formData) => request({
  url: '/api/project/message/file/upload',
  method: 'post',
  data: formData,
  headers: { 'Content-Type': 'multipart/form-data' }
})
export const getDiscussionFiles = (messageId) => request({ url: `/api/project/message/file/list/${messageId}`, method: 'get' })

export const getPlanPage = (params) => request({ url: '/api/project/plan/page', method: 'get', params })
export const getPlanList = (params) => request({ url: '/api/project/plan/list', method: 'get', params })
export const getPlanById = (id) => request({ url: `/api/project/plan/${id}`, method: 'get' })
export const createPlan = (data) => request({ url: '/api/project/plan', method: 'post', data })
export const updatePlan = (data) => request({ url: '/api/project/plan', method: 'put', data })
export const deletePlan = (id) => request({ url: `/api/project/plan/${id}`, method: 'delete' })

export const getPurchasePage = (params) => request({ url: '/api/purchase/page', method: 'get', params })
export const getPurchaseStat = () => request({ url: '/api/purchase/stat', method: 'get' })
export const getPurchaseById = (id) => request({ url: `/api/purchase/${id}`, method: 'get' })
export const createPurchase = (data) => request({ url: '/api/purchase', method: 'post', data })
export const updatePurchase = (data) => request({ url: '/api/purchase', method: 'put', data })
export const deletePurchase = (id) => request({ url: `/api/purchase/${id}`, method: 'delete' })
export const approvePurchase = (id, data) => request({ url: `/api/purchase/${id}/approve`, method: 'put', data })
export const receivePurchase = (id) => request({ url: `/api/purchase/${id}/receive`, method: 'put' })
export const resubmitPurchase = (id) => request({ url: `/api/purchase/${id}/resubmit`, method: 'put' })

export const getNotificationUnread = () => request({ url: '/api/notification/unread', method: 'get' })
export const getNotificationPage = (params) => request({ url: '/api/notification/page', method: 'get', params })
export const markNotificationRead = (id) => request({ url: `/api/notification/${id}/read`, method: 'put' })
export const markAllNotificationRead = () => request({ url: '/api/notification/read-all', method: 'put' })

export const getSupplierList = () => request({ url: '/api/supplier/list', method: 'get' })
export const getSupplierPage = (params) => request({ url: '/api/supplier/page', method: 'get', params })
export const getSupplierById = (id) => request({ url: `/api/supplier/${id}`, method: 'get' })
export const createSupplier = (data) => request({ url: '/api/supplier', method: 'post', data })
export const updateSupplier = (data) => request({ url: '/api/supplier', method: 'put', data })
export const deleteSupplier = (id) => request({ url: `/api/supplier/${id}`, method: 'delete' })
export const approveSupplier = (id, data) => request({ url: `/api/supplier/${id}/approve`, method: 'put', data })
export const resubmitSupplier = (id) => request({ url: `/api/supplier/${id}/resubmit`, method: 'put' })

export const getDemandPage = (params) => request({ url: '/api/demand/page', method: 'get', params })
export const getDemandStat = () => request({ url: '/api/demand/stat', method: 'get' })
export const createDemand = (data) => request({ url: '/api/demand', method: 'post', data })
export const updateDemand = (data) => request({ url: '/api/demand', method: 'put', data })
export const deleteDemand = (id) => request({ url: `/api/demand/${id}`, method: 'delete' })
export const handleDemand = (id) => request({ url: `/api/demand/${id}/handle`, method: 'put' })
export const completeDemand = (id) => request({ url: `/api/demand/${id}/complete`, method: 'put' })

export const getAnnouncementUnread = () => request({ url: '/api/announcement/unread', method: 'get' })
export const getAnnouncementPage = (params) => request({ url: '/api/announcement/page', method: 'get', params })
export const createAnnouncement = (data) => request({ url: '/api/announcement', method: 'post', data })
export const updateAnnouncement = (data) => request({ url: '/api/announcement', method: 'put', data })
export const deleteAnnouncement = (id) => request({ url: `/api/announcement/${id}`, method: 'delete' })
export const markAnnouncementRead = (id) => request({ url: `/api/announcement/${id}/read`, method: 'put' })
export const markAllAnnouncementRead = () => request({ url: '/api/announcement/read-all', method: 'put' })
