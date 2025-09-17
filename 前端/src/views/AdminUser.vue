<template>
  <div class="user-main">
    <!-- 左侧用户列表区 -->
    <div class="user-list-panel">
      <div class="user-filter-bar">
        <el-select v-model="searchForm.type" placeholder="用户类型" style="width: 120px; height: 38px; margin-right: 10px;" @change="handleSearch" filterable>
          <el-option label="全部" value="" />
          <el-option label="管理员" value="0" />
          <el-option label="护工" value="1" />
        </el-select>
        <el-select v-model="searchForm.status" placeholder="状态" style="width: 120px; height: 38px;" @change="handleSearch" filterable>
          <el-option label="启用" value="1" />
          <el-option label="停用" value="0" />
        </el-select>
      </div>
      <div class="user-search-bar">
        <el-input
          v-model="searchForm.username"
          placeholder="搜索用户名"
          clearable
          @keyup.enter="handleSearch"
          style="width: 220px; height: 38px; margin-bottom: 10px;"
        >
          <template #append>
            <el-button @click="handleSearch" type="primary" style="border-radius:0 20px 20px 0; padding:0 16px; height: 38px;">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>
      <div class="user-list-scroll">
        <div class="user-card"
             v-for="item in tableData"
             :key="item.userId"
             :class="{active: item.userId === selectedUser?.userId}"
             @click="selectUser(item)">
          <img class="avatar" :src="item.image ? (item.image.startsWith('http') ? item.image : baseUrl + item.image) : defaultAvatar" alt="头像" />
          <div class="info">
            <div class="name">{{ item.name }}</div>
            <div class="type">{{ item.type === 0 ? '管理员' : '护工' }}</div>
          </div>
        </div>
      </div>

      <el-button class="register-button" type="primary" @click="showAddUserPanel" style="width: 90%; margin-top: 10px;">
        <el-icon style="margin-right: 8px;"><Plus /></el-icon>添加用户
      </el-button>
	  
	  
	  
	  <div class="customer-pagination">
	          <el-pagination
	            v-model:current-page="currentPage"
	            v-model:page-size="pageSize"
	            :page-sizes="[10]"
	            :background="true"
	            layout="total, prev, pager, next"
	            :total="total"
	            @size-change="handleSizeChange"
	            @current-change="handleCurrentChange"
	          />
	        </div>
	  
	  
	  
    </div>
    <!-- 右侧详情区 -->
    <div class="user-detail-panel">
      <!-- 新增用户表单 -->
      <div v-if="addUserMode">
		  
		  <el-form ref="ruleFormRef" :model="ruleForm" :rules="rules">
			  
        <div class="user-detail-header">
          <div class="avatar-upload-area">
            <div class="avatar-upload-row">
              <div class="avatar-uploader" @click="triggerFileInput">
                <img v-if="ruleForm.image" :src="ruleForm.image" class="avatar-large" />
                <div v-else class="avatar-upload-placeholder">
                  <el-icon class="avatar-uploader-icon"><Plus /></el-icon>
                </div>
                <input type="file" accept="image/*" ref="fileInput" style="display:none" @change="handleFileChange" />
              </div>
              <el-button style="margin-left: 16px;" @click="openCameraDialog">拍照</el-button>
            </div>
            <div class="avatar-upload-text">上传/拍照</div>
          </div>
          <el-dialog v-model="cameraDialogVisible" title="拍照上传头像" width="340px">
            <video ref="videoRef" width="300" height="225" autoplay style="border-radius:12px; background:#000;" />
            <div style="text-align:center; margin-top:10px;">
              <el-button type="primary" @click="capturePhoto">拍照</el-button>
              <el-button @click="closeCameraDialog">取消</el-button>
            </div>
          </el-dialog>
        </div>
        <div class="user-detail-fields">
          <div class="user-detail-field">
            <span class="label">姓名：</span>
            <el-input v-model="ruleForm.name" class="user-detail-edit-input" />
          </div>
          <div class="user-detail-field">
            <span class="label">用户类型：</span>
            <el-select v-model="ruleForm.type" placeholder="用户类型" class="user-detail-edit-input">
              <el-option label="管理员" value="0" />
              <el-option label="护工" value="1" />
            </el-select>
          </div>
          <div class="user-detail-field">
            <span class="label">状态：</span>
            <el-tag :type="ruleForm.status == '1' ? 'success' : 'warning'">
              {{ ruleForm.status == '1' ? '启用' : '禁用' }}
            </el-tag>
            <el-switch v-model="ruleForm.status" active-value="1" inactive-value="0" style="margin-left: 10px;" />
          </div>
          <div class="user-detail-field">
            <span class="label">账号：</span>
            <el-input v-model="ruleForm.account" class="user-detail-edit-input" />
          </div>
          <div class="user-detail-field">
            <span class="label">密码：</span>
            <el-input v-model="ruleForm.password" show-password class="user-detail-edit-input" />
          </div>
          <div class="user-detail-field">
            <span class="label">联系电话：</span>
            <el-input v-model="ruleForm.tel" class="user-detail-edit-input" />
          </div>
          <div class="user-detail-field">
            <span class="label">邮箱：</span>
            <el-input v-model="ruleForm.email" class="user-detail-edit-input" />
          </div>
        </div>
        <div class="user-detail-actions">
          <el-button type="primary" class="save-btn" @click="submitForm">
            <el-icon style="margin-right: 4px"><Check /></el-icon>保存
          </el-button>
          <el-button class="delete-btn" @click="resetAddUserForm">
            <el-icon style="margin-right: 4px"><RefreshRight /></el-icon>重置
          </el-button>
        </div>
		
		</el-form>
		
      </div>
      <!-- 详情区 -->
      <div v-else-if="selectedUser">
        <div class="user-detail-header">
          <img class="avatar-large" :src="selectedUserEdit.image ? (selectedUserEdit.image.startsWith('http') ? selectedUserEdit.image : baseUrl + selectedUserEdit.image) : defaultAvatar" alt="头像" />
        </div>
        <div class="user-detail-fields">
          <div class="user-detail-field">
            <span class="label">姓名：</span>
            <el-input v-model="selectedUserEdit.name" class="user-detail-edit-input" />
          </div>
          <div class="user-detail-field">
            <span class="label">用户类型：</span>
            <el-select v-model="selectedUserEdit.type" placeholder="用户类型" class="user-detail-edit-input">
              <el-option label="管理员" :value="0" />
              <el-option label="护工" :value="1" />
            </el-select>
          </div>
          <div class="user-detail-field">
            <span class="label">状态：</span>
            <el-tag :type="selectedUserEdit.status == '1' ? 'success' : 'warning'">
              {{ selectedUserEdit.status == '1' ? '启用' : '禁用' }}
            </el-tag>
            <el-switch v-model="selectedUserEdit.status" :active-value=1 :inactive-value=0 style="margin-left: 10px;" />
          </div>
          <div class="user-detail-field">
            <span class="label">账号：</span>
            <el-input v-model="selectedUserEdit.account" class="user-detail-edit-input" />
          </div>
          <div class="user-detail-field">
            <span class="label">密码：</span>
            <el-input v-model="selectedUserEdit.password" show-password class="user-detail-edit-input" />
          </div>
          <div class="user-detail-field">
            <span class="label">联系电话：</span>
            <el-input v-model="selectedUserEdit.tel" class="user-detail-edit-input" />
          </div>
          <div class="user-detail-field">
            <span class="label">邮箱：</span>
            <el-input v-model="selectedUserEdit.email" class="user-detail-edit-input" />
          </div>
        </div>
        <div class="user-detail-actions">
          <el-button type="primary" class="save-btn" @click="saveUserEdit">
            <el-icon style="margin-right: 4px"><Check /></el-icon>保存
          </el-button>
          <el-button type="danger" class="delete-btn" @click="handleDeleteUser(selectedUserEdit)">
            <el-icon style="margin-right: 4px"><DeleteFilled /></el-icon>删除
          </el-button>
        </div>
      </div>
      <div v-else class="empty-tip">请选择左侧用户查看详情</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue';
import { ElMessage,ElMessageBox } from 'element-plus';
import { Search, RefreshRight, Plus, Edit, DeleteFilled } from '@element-plus/icons-vue';
import axios from 'axios';

// 分页相关
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

// 搜索表单
const searchForm = reactive({
  username: '',
  type: '',
  status: '1'
});

// 表格数据
const tableData = ref([]);
const recoverTableData = ref([]);

// 表单相关
const formSize = ref('default');
const dialogFormVisible = ref(false);
const dialogFormVisible2 = ref(false);
const ruleFormRef = ref(null);
const ruleFormRef2 = ref(null);
const currentUserId = ref(null);

// 添加用户表单
const ruleForm = reactive({
  account: '',
  password: '',
  name: '',
  tel: '',
  email: '',
  type: '1',
  status: '1',
  image: null,
  imageFile: null
});

// 编辑用户表单
const ruleForm2 = reactive({
  userId: null,
  account: '',
  password: '',
  name: '',
  tel: '',
  email: '',
  type: '',
  status: ''
});

// 表单验证规则
const rules = reactive({
  account: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  tel: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号码', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
  ]
});

const rules2 = reactive({
  password: [
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  
  tel: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号码', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
  ]
});

const baseUrl = 'http://localhost:9000';
const defaultAvatar = '';
const selectedUser = ref(null);
const selectedUserEdit = ref({});
const addUserMode = ref(false);

const fileInput = ref(null);
const videoRef = ref(null);
const cameraDialogVisible = ref(false);

const triggerFileInput = () => fileInput.value && fileInput.value.click();
// const handleFileChange = (e) => {
//   const file = e.target.files[0];
//   if (!file) return;
//   ruleForm.imageFile = file;
//   const reader = new FileReader();
//   reader.onload = (ev) => {
//     ruleForm.image = ev.target.result;
//   };
//   reader.readAsDataURL(file);
// };

const handleFileChange = (e) => {
  const file = e.target.files[0];
  if (!file) return;
  
  // 验证文件类型是否为图片
  const isImage = file.type.includes('image');
  if (!isImage) {
    ElMessage.error('只能上传图片文件');
    return;
  }
  
  // 更新表单数据
  ruleForm.imageFile = file;
  
  // 添加图片预览
  const reader = new FileReader();
  reader.onload = (ev) => {
    ruleForm.image = ev.target.result;
  };
  reader.readAsDataURL(file);
};

function dataURLtoFile(dataurl, filename) {
  const arr = dataurl.split(',');
  const mime = arr[0].match(/:(.*?);/)[1];
  const bstr = atob(arr[1]);
  let n = bstr.length;
  const u8arr = new Uint8Array(n);
  while(n--){
    u8arr[n] = bstr.charCodeAt(n);
  }
  return new File([u8arr], filename, {type:mime});
}

const openCameraDialog = () => {
  cameraDialogVisible.value = true;
  navigator.mediaDevices.getUserMedia({ video: true }).then(stream => {
    videoRef.value.srcObject = stream;
  });
};
const closeCameraDialog = () => {
  cameraDialogVisible.value = false;
  if (videoRef.value && videoRef.value.srcObject) {
    videoRef.value.srcObject.getTracks().forEach(track => track.stop());
  }
};
const capturePhoto = () => {
  const video = videoRef.value;
  const canvas = document.createElement('canvas');
  canvas.width = video.videoWidth;
  canvas.height = video.videoHeight;
  canvas.getContext('2d').drawImage(video, 0, 0, canvas.width, canvas.height);
  const dataUrl = canvas.toDataURL('image/png');
  ruleForm.image = dataUrl;
  ruleForm.imageFile = dataURLtoFile(dataUrl, 'avatar.png');
  closeCameraDialog();
};

// 获取分页完毕的一页用户列表
const fetchUserList = (searchParams) => {
  return axios.get(`/user/list`, {
    params: {
      ...searchParams,
      current: currentPage.value,
      pageSize: pageSize.value
    }
  }).then(response => {
    const rb = response.data;
    if (rb.states === 200) {
        total.value= rb.total;
      return rb.data;
    } else {
      ElMessage.error(rb.msg);
      return [];
    }
  }).catch(error => {
    console.error(error);
    ElMessage.error('获取用户列表失败');
    return [];
  });
};

// 初始化数据
const init = async () => {
  try {
    // 构建搜索参数
    const searchParams = {
      username: '',
      type: '',
      status: '1' // 默认筛选启用用户
    };
    
    searchForm.status='1';
    
    // 再获取当前页的用户列表
    const userList = await fetchUserList(searchParams);
    tableData.value = userList;
    recoverTableData.value = userList;
  } catch (error) {
    console.error(error);
  }
};

// 表格行样式
const tableRowClassName = ({ row, rowIndex }) => {
  if (row.type == '1') {
    return 'nurse-row';
  } else if (row.type == '0') {
    return 'admin-row';
  }
  return '';
};

// 搜索用户
const handleSearch = async () => {
  try {
    // 构建搜索参数（使用搜索表单中的值）
    const searchParams = {
      username: searchForm.username,
      type: searchForm.type,
      status: searchForm.status
    };
    
    // 重置到第一页
    currentPage.value = 1;
    
    // 再获取当前页的用户列表
    const userList = await fetchUserList(searchParams);
    tableData.value = userList;
  } catch (error) {
    console.error(error);
  }
};

const handleEnable = (row) => {
  ElMessageBox.confirm('确定要启用该用户吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
   .then(() => {
      axios.put(`/user/restore/${row.userId}`)
       .then(response => {
          const rb = response.data;
          if (rb.states === 200) {
            ElMessage.success('启用成功');
            init(); // 刷新数据
          } else {
            ElMessage.error('启用失败，请检查后再试');
          }
        })
       .catch(error => {
          console.error(error);
          ElMessage.error('启用失败，服务器错误');
        });

      init(); // 刷新数据
    })
   .catch(() => {
      // 用户点击取消
      ElMessage.info('已取消启用');
    });
};

const handleNextpage = async () => {
  try {
    const searchParams = {
      username: searchForm.username,
      type: searchForm.type,
      status: searchForm.status
    };
    
    // 再获取当前页的用户列表
    const userList = await fetchUserList(searchParams);
    tableData.value = userList;
  } catch (error) {
    console.error(error);
  }
};

// 重置搜索
const handleReset = () => {
  searchForm.username = '';
  searchForm.type = '';
  searchForm.status = '1'; // 重置为默认筛选启用用户
  handleSearch(); // 调用搜索方法刷新数据
};

// 编辑用户
const handleEdit = (index, row) => {
  currentUserId.value = row.userId;
  // 复制当前行数据到编辑表单
  ruleForm2.userId = row.userId;
  ruleForm2.account = row.account;
  ruleForm2.password = row.password;
  ruleForm2.name = row.name;
  ruleForm2.tel = row.tel;
  ruleForm2.email = row.email;
  ruleForm2.type = row.type.toString();
  ruleForm2.status = row.status.toString();

  dialogFormVisible2.value = true;
};

// 删除用户
const handleDelete = (index, row) => {
  ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(() => {
      // 用户点击确定
      axios.delete(`/user/delete/${row.userId}`) // 注意这里使用 row.id 而不是 row.userId（根据你的数据结构调整）
        .then(response => {
          const rb = response.data;
          if (rb.states === 200) { // 根据你的后端约定使用正确的状态码字段
            ElMessage.success('删除成功');
            init(); // 刷新数据
          } else {
            ElMessage.error('删除失败，请检查后再试');
          }
        })
        .catch(error => {
          console.error(error);
          ElMessage.error('删除失败，服务器错误');
        });
    })
    .catch(() => {
      // 用户点击取消
      ElMessage.info('已取消删除');
    });
};

// 提交添加用户表单
// const submitForm = () => {
//   if (!ruleFormRef.value) return;
//   ruleFormRef.value.validate(valid => {
//     if (valid) {
//       // 组装FormData
//       const formData = new FormData();
//       const userFields = [
//         'account', 'password', 'name', 'tel', 'email', 'type', 'status'
//       ];
//       userFields.forEach(key => {
//         if (ruleForm[key] !== undefined && ruleForm[key] !== null && ruleForm[key] !== '') {
//           formData.append(key, ruleForm[key]);
//         }
//       });
//       if (ruleForm.imageFile) {
//         formData.append('avatar', ruleForm.imageFile);
//       }
//       axios.post('/user/add', formData).then(response => {
//         const rb = response.data;
//         if (rb.states === 200) {
//           ElMessage.success('添加成功');
//           addUserMode.value = false;
//           init();
//         } else {
//           ElMessage.error('添加失败，请检查后再试');
//         }
//       }).catch(error => {
//         console.error(error);
//         ElMessage.error('添加失败，服务器错误');
//       });
//     }
//   });

const submitForm = () => {
  ruleFormRef.value.validate((valid) => {
    if (valid) {
      const formData = new FormData();
      
      // 直接添加表单字段，不转换为 JSON
      formData.append('account', ruleForm.account);
      formData.append('password', ruleForm.password);
      formData.append('name', ruleForm.name);
      formData.append('tel', ruleForm.tel);
      formData.append('email', ruleForm.email);
      formData.append('type', ruleForm.type);
      formData.append('status', ruleForm.status);
      
      // 添加头像文件
      if (ruleForm.imageFile) {
        formData.append('avatar', ruleForm.imageFile);
      }
      
      // 发送请求，手动设置 Content-Type
      axios.post('/user/add', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }).then((response) => {
        if (response.data.states === 200) {
          ElMessage.success('添加成功');
          addUserMode.value = false;
          init();
        } else {
          ElMessage.error('添加失败，请重试');
        }
      }).catch((error) => {
        console.error('添加失败:', error);
        ElMessage.error('添加失败，请重试');
      });
    } else {
      ElMessage.error('请填写所有必填字段');
      return false;
    }
  });
};


// 提交编辑用户表单
const submitForm2 = () => {
  if (!ruleFormRef2.value) return;
  ruleFormRef2.value.validate(valid => {
    if (valid) {
      // 调用后端API更新用户
      axios.put('/user/update', ruleForm2).then(response => {
        const rb = response.data;
        if (rb.states === 200) {
          ElMessage.success('更新成功');
          dialogFormVisible2.value = false;
          init();
        } else {
          ElMessage.error('更新失败，请检查后再试');
        }
      }).catch(error => {
        console.error(error);
        ElMessage.error('更新失败，服务器错误');
      });
    }
  });
};

// 取消添加表单
const cancelForm = () => {
  dialogFormVisible.value = false;
  ruleFormRef.value.resetFields();
};

// 取消编辑表单
const cancelForm2 = () => {
  dialogFormVisible2.value = false;
  ruleFormRef2.value.resetFields();
};

// 页面大小变化时
const handleSizeChange = (newSize) => {
  pageSize.value = newSize;
  handleSearch(); // 重新加载数据
};

// 当前页变化时
const handleCurrentChange = (newPage) => {
  currentPage.value = newPage;
  handleNextpage(); // 重新加载数据
};

const selectUser = (item) => {
  addUserMode.value = false;
  selectedUser.value = item;
  selectedUserEdit.value = { ...item };
};

const saveUserEdit = () => {
  // 直接保存编辑
  axios.put('/user/update', selectedUserEdit.value).then(response => {
    const rb = response.data;
    if (rb.states === 200) {
      ElMessage.success('保存成功');
      init();
    } else {
      ElMessage.error('保存失败，请检查后再试');
    }
  }).catch(error => {
    console.error(error);
    ElMessage.error('保存失败，服务器错误');
  });
};

const handleDeleteUser = (row) => {
  ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(() => {
      axios.delete(`/user/delete/${row.userId}`)
        .then(response => {
          const rb = response.data;
          if (rb.states === 200) {
            ElMessage.success('删除成功');
            selectedUser.value = null;
            init();
          } else {
            ElMessage.error('删除失败，请检查后再试');
          }
        })
        .catch(error => {
          console.error(error);
          ElMessage.error('删除失败，服务器错误');
        });
    })
    .catch(() => {
      ElMessage.info('已取消删除');
    });
};

function showAddUserPanel() {
  addUserMode.value = true;
  selectedUser.value = null;
  // 重置表单
  Object.assign(ruleForm, {
    account: '',
    password: '',
    name: '',
    tel: '',
    email: '',
    type: '1',
    status: '1',
    image: null,
    imageFile: null
  });
}

function resetAddUserForm() {
  Object.assign(ruleForm, {
    account: '',
    password: '',
    name: '',
    tel: '',
    email: '',
    type: '1',
    status: '1',
    image: null,
    imageFile: null
  });
}

init();
</script>

<style scoped>
.user-main {
  display: flex;
  height: 82.5vh;
  background: #f7faff;
  border-radius: 16px;
  box-shadow: 0 4px 24px rgba(0,0,0,0.04);
}
.user-list-panel {
  width: 320px;
  background: #fff;
  border-right: 1px solid #f0f0f0;
  padding: 10px 0 0 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  height: 100%;
}
.user-filter-bar {
  width: 90%;
  display: flex;
  flex-direction: row;
  align-items: center;
  margin-bottom: 8px;
  margin-top: 2px;
}
.user-search-bar {
  width: 90%;
  display: flex;
  flex-direction: row;
  align-items: center;
  margin-bottom: 8px;
}
.user-search-bar :deep(.el-input__wrapper) {
  border-radius: 20px 0 0 20px !important;
}
.user-search-bar :deep(.el-input-group__append) {
  background: #409EFF;
  color: #fff;
  border-radius: 0 20px 20px 0 !important;
  padding: 0 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
}
.user-search-bar :deep(.el-input-group__append .el-icon) {
  font-size: 18px;
}
.user-list-scroll {
  flex: 1;
  width: 100%;
  overflow-y: auto;
  max-height: 55vh;
  margin-bottom: 8px;
}
.user-card {
  width: 260px;
  background: #f8f9fa;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  display: flex;
  align-items: center;
  margin-bottom: 18px;
  padding: 16px 18px;
  cursor: pointer;
  transition: box-shadow 0.2s, background 0.2s, border 0.2s;
  border: 2px solid #e0e0e0;
}
.user-card.active {
  border: 2px solid #FFD666;
  background: #fffbe6;
}
.user-card .avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  margin-right: 16px;
  object-fit: cover;
  background: #e0e7ef;
}
.user-card .info {
  flex: 1;
}
.user-card .name {
  font-size: 17px;
  font-weight: bold;
  color: #333;
}
.user-card .type {
  font-size: 14px;
  color: #4a90e2;
  margin-top: 4px;
}
.user-pagination {
  margin-top: auto;
  padding-bottom: 24px;
}
.user-detail-panel {
  flex: 1;
  padding: 40px 60px;
  background: #f7faff;
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
}
.user-detail-header {
  display: flex;
  align-items: flex-start;
  margin-bottom: 32px;
}
.avatar-large {
  width: 90px;
  height: 90px;
  border-radius: 50%;
  object-fit: cover;
  background: #e0e7ef;
  margin-right: 32px;
  margin-left: 0;
}
.user-detail-fields {
  margin-top: 0;
  display: flex;
  flex-direction: column;
  gap: 18px;
}
.user-detail-field {
  display: flex;
  align-items: center;
  font-size: 16px;
  margin-bottom: 6px;
}
.user-detail-field .label {
  width: 110px;
  color: #888;
  font-weight: bold;
  text-align: left;
}
.user-detail-edit-input {
  width: 320px;
}
.user-detail-actions {
  margin-top: 32px;
  display: flex;
  gap: 18px;
}
.save-btn {
  background: linear-gradient(90deg, #409EFF 0%, #66b1ff 100%) !important;
  color: #fff !important;
  border-radius: 20px !important;
  font-weight: bold;
  font-size: 16px;
  padding: 0 22px;
  margin-left: 0;
  transition: background 0.2s;
}
.save-btn:hover {
  background: #66b1ff !important;
}
.delete-btn {
  background: linear-gradient(90deg, #ff4d4f 0%, #ff7875 100%) !important;
  color: #fff !important;
  border-radius: 20px !important;
  font-weight: bold;
  font-size: 16px;
  padding: 0 22px;
  margin-left: 0;
  transition: background 0.2s;
}
.delete-btn:hover {
  background: #ff7875 !important;
}
.empty-tip {
  color: #aaa;
  font-size: 18px;
  text-align: center;
  margin-top: 120px;
}
.register-button {
  background-color: #3a8ee6 !important;
  font-weight: bold;
  border-radius: 20px !important;
  font-size: 16px;
  margin-bottom: 10px;
}
.register-button:hover {
  background-color: #1e68c8 !important;
}
.avatar-upload-area {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  justify-content: center;
}
.avatar-upload-row {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: flex-start;
  gap: 32px; /* 拉开与拍照按钮的距离 */
}
.avatar-uploader {
  border: 2.5px dashed #409EFF;
  border-radius: 50%;
  width: 100px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 4px;
  position: relative;
  background: #fafdff;
  transition: border-color 0.2s;
  cursor: pointer;
}
.avatar-uploader:hover {
  border-color: #66b1ff;
}
.avatar-upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 90px;
  height: 90px;
}
.avatar-uploader-icon {
  font-size: 48px;
  color: #8c939d;
}
.avatar-large {
  border-radius: 50%;
  width: 90px !important;
  height: 90px !important;
  object-fit: cover;
  background: #e0e7ef;
}
.avatar-upload-text {
  font-size: 14px;
  color: #8c939d;
  margin-top: 8px;
  text-align: left;
}
</style>