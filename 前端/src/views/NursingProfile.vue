<template>
  <div class="profile-bg">
    <div class="profile-outer-card">
      <div class="profile-flex-row">
        <!-- 左侧：账号+基本信息合并卡片 -->
        <el-card class="profile-card profile-info-card">
          <template #header>
            <div class="profile-card-header">
              <el-icon><User /></el-icon>
              <span>账号信息</span>
            </div>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="账号">
              <el-icon style="margin-right:4px;"><User /></el-icon>{{ userForm.account }}
            </el-descriptions-item>
            <el-descriptions-item label="姓名">
              <el-icon style="margin-right:4px;"><User /></el-icon>{{ userForm.name }}
            </el-descriptions-item>
            <el-descriptions-item label="手机号">
              <el-icon style="margin-right:4px;"><Document /></el-icon>{{ userForm.tel }}
            </el-descriptions-item>
            <el-descriptions-item label="邮箱">
              <el-icon style="margin-right:4px;"><Document /></el-icon>{{ userForm.email }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
        <!-- 右侧：修改密码卡片 -->
        <el-card class="profile-card profile-pwd-card">
          <template #header>
            <div class="profile-card-header">
              <el-icon><Lock /></el-icon>
              <span>修改密码</span>
            </div>
          </template>
          <el-form ref="userFormEl" :model="userForm" label-width="120px" :rules="rules" class="profile-form">
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="userForm.newPassword" type="password" placeholder="请输入新密码"></el-input>
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input v-model="userForm.confirmPassword" type="password" placeholder="请再次输入新密码"></el-input>
            </el-form-item>
            <el-form-item>
              <div class="profile-btn-row">
                <el-button type="primary" @click="submitForm">更新信息</el-button>
                <el-button @click="resetForm">重置</el-button>
              </div>
            </el-form-item>
          </el-form>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
import { User, Document, Lock } from '@element-plus/icons-vue';

const userForm = ref({
  user_id: null,
  account: '',
  currentPassword: '',
  newPassword: '',
  confirmPassword: '',
  name: '',
  tel: '',
  email: ''
});

const rules = ref({
  currentPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度应在6到20个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== userForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  tel: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    {
      pattern: /^1[3-9]\d{9}$/,
      message: '请输入有效的手机号',
      trigger: 'blur'
    }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    {
      type: 'email',
      message: '请输入有效的邮箱地址',
      trigger: 'blur'
    }
  ]
});

const userId = ref(null);
const loading = ref(false);
const userFormEl = ref(null);
const router = useRouter();

const loadUserInfo = async () => {
  loading.value = true;
  userId.value = localStorage.getItem('userId');
  try {
    const response = await axios.get(`/user/careStaff?userId=${userId.value}`);
    if (response.data.states === 200) {
      const user = response.data.data;
      userForm.value.user_id = user.userId;
      userForm.value.account = user.account;
      userForm.value.name = user.name;
      userForm.value.tel = user.tel;
      userForm.value.email = user.email;
    } else {
      ElMessage.error('获取用户信息失败');
    }
  } catch (error) {
    console.error('获取用户信息失败:', error);
    ElMessage.error('获取用户信息失败');
  } finally {
    loading.value = false;
  }
};

const submitForm = async () => {
  try {
    // 创建一个用于提交的用户对象，包含所有后端需要的字段
    const updatedUser = {
      userId: userForm.value.user_id,
      account: userForm.value.account,
      password: userForm.value.newPassword, // 假设新密码是用户想要更新的密码
      name: userForm.value.name,
      tel: userForm.value.tel,
      email: userForm.value.email,
      type: 0, // 如果 type 在前端没有修改，可能需要从原 userForm 获取
      status: 1 // 同样，status 如果没有修改，从原 userForm 获取
    };

    // 验证表单
    const form = userFormEl.value;
    if (!form) {
      console.error('Form ref is not properly initialized');
      return;
    }
    await form.validate();

    // 发送更新请求
    const response = await axios.put('/user/update', updatedUser);

    if (response.data.states === 200) {
      ElMessage.success('更新成功');
      // 重置表单并回到登录页
      resetFormAndNavigate();
    } else {
      ElMessage.error('更新失败');
    }
  } catch (error) {
    console.error('更新用户信息失败:', error);
    ElMessage.error('更新用户信息失败');
  }
};

const resetFormAndNavigate = () => {
  // 清除表单数据
  userForm.value.user_id = '';
  userForm.value.account = '';
  userForm.value.name = '';
  userForm.value.tel = '';
  userForm.value.email = '';
  userForm.value.newPassword = '';
  userForm.value.confirmPassword = '';

  // 移除本地存储的用户信息
  localStorage.removeItem('userId');

  // 跳转到登录页
  router.push('/login');
};

onMounted(() => {
  loadUserInfo();
});
</script>

<style scoped>
.profile-bg {
  background: linear-gradient(135deg, #f7faff 0%, #e3f2fd 100%);
}
.profile-outer-card {
  height: 70vh;
  background: #fff;
  border-radius: 32px;
  box-shadow: 0 8px 40px rgba(64,158,255,0.10);
  padding: 48px 48px 40px 48px;
  max-width: 1300px;
  margin: 0 auto;
}
.profile-flex-row {
  display: flex;
  flex-direction: row;
  gap: 40px;
  align-items: flex-start;
}
.profile-card {
  border-radius: 16px;
  box-shadow: 0 4px 24px rgba(64,158,255,0.08);
  min-width: 380px;
}
.profile-info-card {
  flex: 1.2;
}
.profile-pwd-card {
  flex: 1;
  min-width: 340px;
}
.profile-card-header {
  display: flex;
  align-items: center;
  font-size: 20px;
  font-weight: bold;
  gap: 8px;
  color: #1976d2;
}
.profile-form {
  margin-top: 16px;
}
.profile-btn-row {
  display: flex;
  justify-content: flex-end;
  gap: 16px;
}
</style>