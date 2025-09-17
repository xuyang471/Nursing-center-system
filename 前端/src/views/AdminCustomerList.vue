<template>
  <div class="customer-toolbar">
    <div class="toolbar-left">
      <el-input
        v-model="searchName"
        placeholder="请输入客户姓名"
        clearable
        class="search-input"
      />
      <el-button class="search-btn" type="primary" round @click="handleSearch">
        <el-icon><Search /></el-icon>搜索
      </el-button>
      <el-button class="reset-btn" type="info" round @click="handleReset">
        <el-icon><RefreshRight /></el-icon>重置
      </el-button>
    </div>
    <div class="toolbar-right">
      <el-button class="register-btn" type="success" round @click="dialogFormVisible = true">
        <el-icon><Plus /></el-icon>登记
      </el-button>
    </div>
  </div>
  <div class="filter-bar">
    <div class="filter-label">状态：</div>
    <div class="status-group">
      <el-button :class="['status-btn', searchStatus==='1' && 'active']" round @click="change('1')">正常状态</el-button>
      <el-button :class="['status-btn', searchStatus==='2' && 'active', 'out']" round @click="change('2')">已外出</el-button>
      <el-button :class="['status-btn', searchStatus==='3' && 'active', 'leave']" round @click="change('3')">已退住</el-button>
    </div>
    <div class="filter-label" style="margin-left:32px;">类型：</div>
    <div class="type-group">
      <el-button :class="['type-btn', searchType==='2' && 'active']" round @click="changeType('2')">全部</el-button>
      <el-button :class="['type-btn', searchType==='0' && 'active', 'nurse']" round @click="changeType('0')">护理</el-button>
      <el-button :class="['type-btn', searchType==='1' && 'active', 'self']" round @click="changeType('1')">自理</el-button>
    </div>
  </div>
  <div class="filter-divider"></div>
  <div class="card-display-container">
    <div class="customer-list">
      <el-card
        class="customer-card"
        v-for="(row, index) in tableData"
        :key="row.customerId"
        shadow="hover"
        @click="handleEdit(row)"
      >
        <span
          v-if="row.status === 3"
          class="delete-x"
          @click.stop="confirmDelete(index, row)"
          title="删除客户"
        >×</span>
        <el-avatar
          :src="row.image ? 'http://localhost:9000' + row.image : ''"
          size="large"
          class="customer-avatar"
        />
        <div class="user-name">{{ row.name }}</div>
        <div class="user-phone"><el-icon><Phone /></el-icon>{{ row.tel }}</div>
        <div class="user-bed">床位号：{{ row.number }}</div>
        <el-tag :type="row.type === 0 ? 'success' : 'primary'" round>
          {{ row.type === 0 ? '护理' : '自理' }}
        </el-tag>
      </el-card>
    </div>
  </div>
  <div class="pagination-wrapper">
    <el-pagination
      v-model:current-page="currentPage"
      :page-size="10"
      :page-sizes="[10]"
      :background="background"
      layout="total, prev, pager, next, jumper"
      :total="total"
      @current-change="handleCurrentChange"
    />
  </div>
  
  <el-dialog v-model="dialogFormVisible" title="客户登记" width="600px" class="register-dialog">
    <el-card class="form-card">
      <el-steps :active="stepActive" finish-status="success" align-center style="margin-bottom:18px;">
        <el-step title="基本信息" />
        <el-step title="入住信息" />
        <el-step title="客户头像" />
      </el-steps>
      <el-form ref="ruleFormRef" :model="ruleForm" :rules="rules" label-width="100px" class="step-form" :size="formSize" status-icon>
        <template v-if="stepActive === 0">
          <el-row :gutter="18">
            <el-col :span="24">
              <el-form-item label="姓名" prop="name">
                <el-input v-model="ruleForm.name" placeholder="姓名" style="width:300px;" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="18">
            <el-col :span="24">
              <el-form-item label="身份证号" prop="idNum">
                <el-input v-model="ruleForm.idNum" placeholder="身份证号" style="width:300px;" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="18">
            <el-col :span="24">
              <el-form-item label="出生日期" prop="birthDate">
                <el-input v-model="ruleForm.birthDate" disabled style="width:300px;" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="18">
            <el-col :span="24">
              <el-form-item label="年龄" prop="age">
                <el-input v-model="ruleForm.age" disabled style="width:300px;" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="18">
            <el-col :span="24">
              <el-form-item label="性别" prop="gender">
                <el-radio-group v-model="ruleForm.gender">
                  <el-radio label="M">男</el-radio>
                  <el-radio label="F">女</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
        </template>
        <template v-else-if="stepActive === 1">
          <el-row :gutter="18">
            <el-col :span="12">
              <el-form-item label="老人类型" prop="type">
                <el-select v-model="ruleForm.type" placeholder="类型" style="width:300px;">
                  <el-option label="护理" value="0" />
                  <el-option label="自理" value="1" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="血型" prop="bloodType">
                <el-select v-model="ruleForm.bloodType" placeholder="血型" style="width:300px;">
                  <el-option label="A型" value="A型" />
                  <el-option label="B型" value="B型" />
                  <el-option label="AB型" value="AB型" />
                  <el-option label="O型" value="O型" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="18">
            <el-col :span="12">
              <el-form-item label="家属" prop="family">
                <el-input v-model="ruleForm.family" placeholder="家属" style="width:300px;" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="电话" prop="tel">
                <el-input v-model="ruleForm.tel" placeholder="电话" style="width:300px;" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="18">
            <el-col :span="12">
              <el-form-item label="楼栋" prop="building">
                <el-input v-model="ruleForm.building" disabled style="width:300px;" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="楼层" prop="floor">
                <el-select v-model="ruleForm.floor" placeholder="楼层" @change="getRoomsByFloor" style="width:300px;">
                  <el-option v-for="floor in floors" :key="floor" :label="floor" :value="floor" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="18">
            <el-col :span="12">
              <el-form-item label="房间" prop="room">
                <el-select v-model="ruleForm.room" placeholder="房间" @change="getBedsByRoom" style="width:300px;">
                  <el-option v-for="room in rooms" :key="room" :label="room" :value="room" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="床位" prop="number">
                <el-select v-model="ruleForm.number" placeholder="床位" style="width:300px;">
                  <el-option v-for="bed in beds" :key="bed.bedId" :label="bed.number" :value="bed.number" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="18">
            <el-col :span="24">
              <el-form-item label="合同到期" prop="deadline">
                <el-date-picker
                  v-model="ruleForm.deadline"
                  type="date"
                  placeholder="合同到期"
                  style="width:300px;"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </template>
        <template v-else-if="stepActive === 2">
          <el-row>
            <el-col :span="24" style="text-align:center;">
              <el-form-item prop="image">
                <input type="file" accept="image/*" ref="fileInput" style="display:none" @change="handleFileChange" />
                <div class="avatar-uploader" @click="triggerFileInput">
                  <el-avatar v-if="ruleForm.image" :src="ruleForm.image" :size="90" class="avatar-preview" />
                  <div v-else class="avatar-upload-placeholder">
                    <el-icon class="avatar-uploader-icon"><Plus /></el-icon>
                  </div>
                </div>
                <el-button type="primary" size="small" @click="openCameraDialog" style="margin-left:18px;">拍照</el-button>
                <div class="avatar-upload-text">上传/拍照</div>
              </el-form-item>
            </el-col>
          </el-row>
          <el-dialog v-model="cameraDialogVisible" title="拍照上传头像" width="340px">
            <video ref="videoRef" width="300" height="225" autoplay style="border-radius:12px; background:#000;" />
            <div style="text-align:center; margin-top:10px;">
              <el-button type="primary" @click="capturePhoto">拍照</el-button>
              <el-button @click="closeCameraDialog">取消</el-button>
            </div>
          </el-dialog>
        </template>
        <div class="dialog-footer step-footer">
          <el-button v-if="stepActive > 0" @click="stepActive--">上一步</el-button>
          <el-button v-if="stepActive < 2" type="primary" @click="nextStep">下一步</el-button>
          <el-button v-if="stepActive === 2" type="success" @click="submitForm(ruleFormRef)">完成</el-button>
          <el-button @click="qvxiao">取消</el-button>
        </div>
      </el-form>
    </el-card>
  </el-dialog>
  
  <el-dialog v-model="dialogFormVisible2" title="修改信息" width="700px" class="edit-dialog" :close-on-click-modal="false">
    <div class="form-section-title">基本信息</div>
    <el-form
      ref="ruleFormRef2"
      :model="ruleForm2"
      :rules="rules2"
      label-width="100px"
      class="demo-ruleForm"
      :size="formSize"
      status-icon
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="序号" prop="customerId" >
            <el-input v-model="ruleForm2.customerId" disabled style="width:300px; height: 25px;"/>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="姓名" prop="name" required>
            <el-input v-model="ruleForm2.name" placeholder="请输入姓名" style="width:300px; height: 25px;" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="身份证号" prop="idNum" required>
            <el-input v-model="ruleForm2.idNum" placeholder="请输入身份证号" style="width:300px;height: 25px;" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="出生日期" prop="birthDate">
            <el-input v-model="ruleForm2.birthDate" disabled style="width:300px;height: 25px;" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="年龄" prop="age">
            <el-input v-model="ruleForm2.age" disabled style="width:300px;height: 25px;" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="性别" prop="gender" required>
            <el-radio-group v-model="ruleForm2.gender" style="height: 25px;">
              <el-radio label="M">男</el-radio>
              <el-radio label="F">女</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>
      <div class="form-section-title">联系方式与状态</div>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="老人类型" prop="type" required>
            <el-select v-model.number="ruleForm2.type" placeholder="请选择老人类型" style="width:300px;height: 25px;">
              <el-option label="护理" :value="0" />
              <el-option label="自理" :value="1" />
            </el-select>

          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="血型" prop="bloodType" required>
            <el-select v-model="ruleForm2.bloodType" placeholder="请选择血型" style="width:300px;height: 25px;">
              <el-option label="A型" value="A型" />
              <el-option label="B型" value="B型" />
              <el-option label="AB型" value="AB型" />
              <el-option label="O型" value="O型" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="家属" prop="family" required>
            <el-input v-model="ruleForm2.family" placeholder="请输入家属姓名" style="width:300px;height: 25px;" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系电话" prop="tel" required>
            <el-input v-model="ruleForm2.tel" placeholder="请输入联系电话" style="width:300px;height: 25px;" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-select v-model="ruleForm2.status" placeholder="请选择状态" style="width:300px;height: 25px;">
              <el-option label="正常状态" :value="1" />
              <el-option label="已外出" :value="2" />
              <el-option label="已退住" :value="3" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="到期时间" prop="deadline" required>
            <el-date-picker
              v-model="ruleForm2.deadline"
              type="date"
              placeholder="选择合同到期时间"
              style="width: 300px;height: 25px;"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="qvxiao2">取消</el-button>
        <el-button type="primary" @click="submitForm2(ruleFormRef2)">确定</el-button>
      </span>
    </template>
  </el-dialog>
  </template>
  
  
  <script setup>
  import {ref,reactive,computed,watch} from 'vue';
  import { ElMessage,ElMessageBox } from 'element-plus';
  //导入需要的图标组件
  import { Search, RefreshRight, Plus, Edit, DeleteFilled, Phone } from '@element-plus/icons-vue';
  import axios from 'axios';
  const searchStatus = ref('1'); // 默认选择"正常状态"
  const currentPage = ref(1);
  const pageSize = ref(10);
  const total = ref(400);
  const searchName=ref('')
  const floors = ref([]);
  const beds = ref([]);
  const searchType = ref('2'); // 新增搜索类型变量，默认为空（全部）
  // 根据房间号获取床位信息
  const getBedsByRoom = (room) => {
    axios.get(`/bedinfo/${room}/bed`).then(response => {
      const rb = response.data;
      if (rb.states === 200) {
        beds.value = rb.data.filter(bed => bed.status === 0);
        // 自动选第一个可用床位并赋值 bedId
        if (beds.value.length > 0) {
          ruleForm.bedId = beds.value[0].bedId;
        }
      }
    }).catch(error => {
      console.error('获取床位信息失败', error);
    });
  };
  // 计算卡片类名
  const cardClass = computed(() => ({
    'self-care-card': row.type === '1',
    'nursing-card': row.type === '0'
  }));
  // 计算属性，用于将 type 数值转换为对应的字符串
  const computedType = computed({
    get: () => {
      return ruleForm2.type === 0 ? '护理' : '自理';
    },
    set: (value) => {
      ruleForm2.type = value === '护理' ? 0 : 1;
    }
  });
  
  
  // 计算属性，用于将 status 数值转换为对应的字符串
  const computedStatus = computed({
    get: () => {
      const statusMap = {
        1: '正常状态',
        2: '已外出',
        3: '已退住'
      };
      return ruleForm2.status ? statusMap[ruleForm2.status] || '未知状态' : '未知状态';
    },
    set: (value) => {
      const statusMap = {
        '正常状态': 1,
        '已外出': 2,
        '已退住': 3
      };
      ruleForm2.status = statusMap[value] || 1;
    }
  });
  // 模拟数据
  const tableData = ref([
    {
      customerId: '',
      name: '',
      age: '',
      gender: '',
      type: '',
      bloodType: '',
      family: '',
      tel: '',
      building: '606',
      room: '',
      number: '',
      checkInTime: '',
      deadline: '',
    },
  ]);
  
  const formSize = ref('default');
  const dialogFormVisible = ref(false);
  const dialogFormVisible2 = ref(false);
  const ruleFormRef = ref(null);
  const ruleFormRef2 = ref(null);
  const rooms = ref([]);
  const ruleForm = reactive({
    customerId: '',
    name: '',
    age: '',
    gender: '',
    idNum: '',
    bloodType: '',
    family: '',
    tel: '',
    building: '606',
    bedId: '',
    checkInTime: '',
    deadline: '',
    levelId: '',
    userId: '',
    status: '',
    type: '',
    image: null,
    imageFile: null
  });
  const ruleForm2 = reactive({
    idNum: '',
    birthDate: '',
    name: '',
    gender: '',
    age: 60,
    type: '',
    bloodType: '',
    tel: '',
    family:'',
    deadline: '',
    status: '' ,// 新增状态字段,
    image: null, // 图片路径
    imageFile: null // 新增图片文件字段
  });
  
  const rules = reactive({
    name: [
      { required: true, message: '请输入客户姓名', trigger: 'blur' },
    ],
    gender: [
      {
        required: true,
        message: '请选择性别',
        trigger: 'change',
      },
    ],
  idNum: [
      { required: true, message: '请输入身份证号', trigger: 'blur' },
      {
        pattern: /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/,
        message: '请输入正确的15位或18位身份证号',
        trigger: 'blur',
      },
      {
        validator: (rule, value, callback) => {
          if (!value) {
            callback(new Error('请输入身份证号'));
          }
          const idNum = value.replace(/ /g, '');
          let birthYear, birthMonth, birthDay, birthDate;
  
          if (idNum.length === 18) {
            birthYear = idNum.substring(6, 10);
            birthMonth = idNum.substring(10, 12);
            birthDay = idNum.substring(12, 14);
            birthDate = `${birthYear}-${birthMonth}-${birthDay}`;
          } else if (idNum.length === 15) {
            birthYear = `19${idNum.substring(6, 8)}`;
            birthMonth = idNum.substring(8, 10);
            birthDay = idNum.substring(10, 12);
            birthDate = `${birthYear}-${birthMonth}-${birthDay}`;
          } else {
            callback(new Error('请输入正确的身份证号'));
          }
  
          // 格式化出生日期为 YYYY-MM-DD
          const formattedBirthDate = formatDate(birthDate);
          ruleForm.birthDate = formattedBirthDate;
  
          // 计算年龄
          const currentYear = new Date().getFullYear();
          const age = currentYear - parseInt(birthYear);
          ruleForm.age = age;
  
          // 验证出生日期是否在2026年以前
          if (parseInt(birthYear) >= 2026) {
            callback(new Error('出生日期必须在2026年以前'));
          }
  
          callback();
        },
        trigger: 'blur',
      },
    ],
    type: [
      {
        required: true,
        message: '请选择老人类型',
        trigger: 'change',
      },
    ],
    bloodType: [
      {
        required: true,
        message: '请选择血型',
        trigger: 'change',
      },
    ],
    tel: [
      {
        required: true,
        message: '请输入联系电话',
        trigger: 'blur',
      },
      {
        pattern: /^1[3-9]\d{9}$/,
        message: '请输入有效的手机号码',
        trigger: 'blur',
      },
    ],
    building: [
      {
        required: true,
        message: '请输入楼栋',
        trigger: 'blur',
      },
    ],
    family: [
      {
        required: true,
        message: '请输入家属姓名',
        trigger: 'blur',
      },
    ],
    deadline: [
      {
        type: 'date',
        required: true,
        message: '请选择合同到期时间',
        trigger: 'change',
      },
    ],
    floor: [
      { required: true, message: '请选择楼层', trigger: 'change' },
    ],
    room: [
      { required: true, message: '请选择房间号', trigger: 'change' },
    ],
    number: [
      { required: true, message: '请选择床位号', trigger: 'change' },
    ],
  });
  const rules2 = reactive({
    name: [
      { required: true, message: '请输入客户姓名', trigger: 'blur' },
    ],
    gender: [
      {
        required: true,
        message: '请选择性别',
        trigger: 'change',
      },
    ],
  idNum: [
      { required: true, message: '请输入身份证号', trigger: 'blur' },
      {
        pattern: /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/,
        message: '请输入正确的15位或18位身份证号',
        trigger: 'blur',
      },
      {
        validator: (rule, value, callback) => {
          if (!value) {
            callback(new Error('请输入身份证号'));
          }
          const idNum = value.replace(/ /g, '');
          let birthYear, birthMonth, birthDay, birthDate;
  
          if (idNum.length === 18) {
            birthYear = idNum.substring(6, 10);
            birthMonth = idNum.substring(10, 12);
            birthDay = idNum.substring(12, 14);
            birthDate = `${birthYear}-${birthMonth}-${birthDay}`;
          } else if (idNum.length === 15) {
            birthYear = `19${idNum.substring(6, 8)}`;
            birthMonth = idNum.substring(8, 10);
            birthDay = idNum.substring(10, 12);
            birthDate = `${birthYear}-${birthMonth}-${birthDay}`;
          } else {
            callback(new Error('请输入正确的身份证号'));
          }
  
          // 格式化出生日期为 YYYY-MM-DD
          const formattedBirthDate = formatDate(birthDate);
          ruleForm2.birthDate = formattedBirthDate;
  
          // 计算年龄
          const currentYear = new Date().getFullYear();
          const age = currentYear - parseInt(birthYear);
          ruleForm2.age = age;
  
          // 验证出生日期是否在2026年以前
          if (parseInt(birthYear) >= 2026) {
            callback(new Error('出生日期必须在2026年以前'));
          }
  
          callback();
        },
        trigger: 'blur',
      },
    ],
    type: [
      {
        required: true,
        message: '请选择老人类型',
        trigger: 'change',
      },
    ],
    bloodType: [
      {
        required: true,
        message: '请选择血型',
        trigger: 'change',
      },
    ],
    tel: [
      {
        required: true,
        message: '请输入联系电话',
        trigger: 'blur',
      },
      {
        pattern: /^1[3-9]\d{9}$/,
        message: '请输入有效的手机号码',
        trigger: 'blur',
      },
    ],
    building: [
      {
        required: true,
        message: '请输入楼栋',
        trigger: 'blur',
      },
    ],
    family: [
      {
        required: true,
        message: '请输入家属姓名',
        trigger: 'blur',
      },
    ],
    deadline: [
      {
        type: 'date',
        required: true,
        message: '请选择合同到期时间',
        trigger: 'change',
      },
    ],
    floor: [
      { required: true, message: '请选择楼层', trigger: 'change' },
    ],
    room: [
      { required: true, message: '请选择房间号', trigger: 'change' },
    ],
    number: [
      { required: true, message: '请选择床位号', trigger: 'change' },
    ],
  });
  
  const submitForm = async () => {
    if (!ruleFormRef.value) return;
    try {
      await ruleFormRef.value.validate();
      // 组装FormData，只传Customer.java里的字段
      const formData = new FormData();
      const customerFields = [
        'customerId', 'name', 'age', 'gender', 'idNum', 'bloodType', 'family', 'tel',
        'building', 'bedId', 'checkInTime', 'deadline', 'levelId', 'userId', 'status', 'type'
      ];
      customerFields.forEach(key => {
        if (ruleForm[key] !== undefined && ruleForm[key] !== null && ruleForm[key] !== '') {
          formData.append(key, ruleForm[key]);
        }
      });
      if (ruleForm.imageFile) {
        formData.append('avatar', ruleForm.imageFile);
      }
      // 提交
      const res = await axios.post('/customer/add', formData);
console.log('新增老人接口返回', res.data);   // 先看看到底长什么样

// 取主键
const customerId = res.data.data;
if (customerId != null) {
  ElMessage.success('登记成功！');

  // 更新床位状态
  await axios.post(`/bedinfo/status/${ruleForm.bedId}/2`);

  // 新增床位使用记录
  await axios.post('/beduse/add', {
    customerId,
    bedId: ruleForm.bedId,
    beginTime: new Date(),
    endTime: ruleForm.deadline,
    status: 1
  });

  dialogFormVisible.value = false;
  init();
} else {
  ElMessage.error(res.data.msg || '登记失败');
}
    } catch (error) {
      
    }
  };
  const submitForm2 = async () => {
    if (!ruleFormRef2.value) return;
    ruleFormRef2.value.validate(async (valid) => {
      if (valid) {
        // 只用JSON方式，不再处理imageFile和FormData
        const formDataToSend = {
          customerId: ruleForm2.customerId,
          name: ruleForm2.name,
          age: ruleForm2.age,
          gender: ruleForm2.gender,
          type: ruleForm2.type,
          bloodType: ruleForm2.bloodType,
          family: ruleForm2.family,
          tel: ruleForm2.tel,
          idNum: ruleForm2.idNum,
          deadline: ruleForm2.deadline,
          status: ruleForm2.status,
          image: ruleForm2.image
        };
        await axios.put('/customer/update', formDataToSend)
          .then(response => {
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
  const qvxiao=()=>{
    ruleFormRef.value.resetFields()
    dialogFormVisible.value=false
  }
  const qvxiao2=()=>{
    ruleFormRef2.value.resetFields()
    dialogFormVisible2.value=false
  }
  
  const cancelForm = () => {
    dialogFormVisible.value = false;
    ruleFormRef.value.resetFields();
  };
  
  const changeType=(type)=>{
    searchType.value=type;
    init()
  }
  // 初始化方法
  // 在 init 方法中初始化时也传递状态参数
  const init = async () => {
    tableData.value=''
    total.value=''
   let url = `customer/all?current=${currentPage.value}&&pageSize=${pageSize.value}&status=${searchStatus.value}&type=${searchType.value}`;
    try {
      const response = await axios.get(url);
      let rb = response.data;
      if (rb.states === 200) {
        total.value = rb.total;
        // 初始化表格数据
        tableData.value = await Promise.all(
          rb.data.map(async (item) => {
            const customerInfo = await getCustomerInfo(item.customerId);
            return {
              ...item,
              checkInTime: formatDateWithTime(new Date(item.checkInTime)),
              floor: customerInfo.floor,
              room: customerInfo.room,
              number: customerInfo.number
            };
          })
        );
      }
    } catch (error) {
      console.log(error);
    }
  };
  init();
  // 获取客户信息，包括楼层、房间号和床位号
  const getCustomerInfo = async (customerId) => {
    try {
      const customerResponse = await axios.get(`/customer/${customerId}`);
      const customerData = customerResponse.data;
      if (customerData.states === 200) {
        const { bedId } = customerData.data;
        const bedResponse = await axios.get(`/bedinfo/${bedId}`);
        const bedData = bedResponse.data;
        if (bedData.states === 200) {
          const { number, room,floor } = bedData.data;
            return { floor, room, number };
          }
        }
      } catch (error) {
      console.error('获取客户信息失败', error);
    }
    return { floor: '', room: '', number: '' };
  };
  // 性别转换函数
  const formatGender = (gender) => {
    return gender === 'M' ? '男性' : gender === 'F' ? '女性' : '未知';
  };
  
  const handleReset = () => {
    searchName.value = '';
    searchStatus.value = '1'; // 重置状态为默认值
    init()
  };
  // 在 handleSearch 方法中添加状态参数
  const handleSearch = () => {
    axios.get(`/customer/search?current=${currentPage.value}&pageSize=${pageSize.value}&name=${searchName.value || ''}&status=${searchStatus.value}&type=${searchType.value}`).then(response => {
      const rb = response.data;
      if (rb.states === 200) {
        tableData.value = rb.data;
        total.value = rb.total;
      }
    }).catch(error => {
      console.error('搜索失败:', error);
    });
  };
  
  const handleSizeChange = (val) => {
    pageSize.value = val;
    currentPage.value = 1;
    fetchData();
  };
  
  const handleCurrentChange = (val) => {
    currentPage.value = val;
    fetchData();
  };
  const change=(status)=>{
    searchStatus.value=status;
    init()
  }
  
  // 在 fetchData 方法中添加状态参数
  const fetchData = async () => {
    try {
      let url;
  if (searchName.value) {
        url = `/customer/search?current=${currentPage.value}&pageSize=${pageSize.value}&name=${searchName.value || ''}&status=${searchStatus.value}&type=${searchType.value}`;
      } else {
        url = `/customer/all?current=${currentPage.value}&pageSize=${pageSize.value}&status=${searchStatus.value}&type=${searchType.value}`;
      }
  
      const response = await axios.get(url);
      const rb = response.data;
  
      if (rb.states === 200) {
        total.value = rb.total;
  
        // 初始化表格数据
        tableData.value = await Promise.all(
          rb.data.map(async (item) => {
            const customerInfo = await getCustomerInfo(item.customerId);
            return {
              ...item,
              checkInTime: formatDateWithTime(new Date(item.checkInTime)),
              floor: customerInfo.floor,
              room: customerInfo.room,
              number: customerInfo.number
            };
          })
        );
      }
    } catch (error) {
      console.log(error);
    }
  };
  // 设置行的类名
  const tableRowClassName = ({ row }) => {
    console.log(row.type)
    if (row.type == '1') {
      return 'self-care-row';
    } else if (row.type == '0') {
      return 'nursing-row';
    }
    return '';
  };
  
  let customerId=ref();
  const handleEdit = (row) => {
    Object.assign(ruleForm2, row);
    dialogFormVisible2.value = true;
  };
  
  // 删除操作
  const handleDelete = (index, row) => {
    ElMessageBox.confirm(
      `确定要移除客户: ${row.name} 吗？`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
      .then(async () => {
        // 先删除客户信息
        const deleteResponse = await axios.post(`/customer/delete?customerId=${row.customerId}`);
        if (deleteResponse.data.states === 200) {
          // 根据 customerId 获取客户信息，包括 bedId
          const customerResponse = await axios.get(`/customer/${row.customerId}`);
          if (customerResponse.data.states === 200) {
            init();
            const { bedId } = customerResponse.data.data;
            // 更新床位状态为 0
            await axios.post(`/bedinfo/update-status/${bedId}`);
            // 更新床位使用记录状态为 0
            await axios.post(`/beduse/update-status`, { customerId: row.customerId, bedId: bedId });
            ElMessage.success('删除成功');
            
          } else {
            ElMessage.error('获取客户信息失败');
          }
        } else {
          ElMessage.error('删除客户信息失败');
        }
      })
      .catch(() => {
        // 用户取消时静默处理，不抛出异常
      });
  };
  
  // 日期时间格式化函数，包含时分秒
  const formatDateWithTime = (date) => {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    const seconds = String(date.getSeconds()).padStart(2, '0');
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
  };
  // 日期格式化函数
  const formatDate = (dateString) => {
    const [year, month, day] = dateString.split('-');
    return `${year}-${month.padStart(2, '0')}-${day.padStart(2, '0')}`;
  };
  
  const getFileName = (path) => {
    return path.substring(path.lastIndexOf('/') + 1);
  };
  
  // 获取楼层列表
  const getFloors = () => {
    axios.get('/bedinfo/floors').then(response => {
      const rb = response.data;
      if (rb.states === 200) {
        floors.value = rb.data;
      }
    }).catch(error => {
      console.error('获取楼层列表失败', error);
    });
  };
  
  // 根据楼层获取房间号
  const getRoomsByFloor = (floor) => {
    axios.get(`/bedinfo/rooms/${floor}`).then(response => {
      const rb = response.data;
      if (rb.states === 200) {
        rooms.value = rb.data;
        if (rooms.value.length > 0) {
          ruleForm.room = rooms.value[0]; // 默认选中第一个房间号
          getBedsByRoom(ruleForm.room); // 根据房间号获取床位信息
        }
      }
    }).catch(error => {
      console.error('获取房间号失败', error);
    });
  };
  
  const fileInput = ref(null);
  const triggerFileInput = () => fileInput.value && fileInput.value.click();
  const handleFileChange = (e) => {
    const file = e.target.files[0];
    if (!file) return;
    ruleForm.imageFile = file;
    const reader = new FileReader();
    reader.onload = (ev) => {
      ruleForm.image = ev.target.result;
    };
    reader.readAsDataURL(file);
  };
  // 拍照（base64）转File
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
  // 拍照后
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
  
  const stepActive = ref(0);
  const cameraDialogVisible = ref(false);
  const videoRef = ref(null);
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
  const nextStep = () => {
    ruleFormRef.value.validate((valid) => {
      if (valid) stepActive.value++;
    });
  };
  
  getFloors(); // 获取楼层列表
  
  // 工具函数：身份证号转出生日期
  function getBirthDateFromIdNum(idNum) {
    if (!idNum) return '';
    let birthYear, birthMonth, birthDay;
    if (idNum.length === 18) {
      birthYear = idNum.substring(6, 10);
      birthMonth = idNum.substring(10, 12);
      birthDay = idNum.substring(12, 14);
    } else if (idNum.length === 15) {
      birthYear = '19' + idNum.substring(6, 8);
      birthMonth = idNum.substring(8, 10);
      birthDay = idNum.substring(10, 12);
    } else {
      return '';
    }
    return `${birthYear}-${birthMonth}-${birthDay}`;
  }
  // 工具函数：老人类型数字转文字
  function getTypeText(type) {
    const map = { 0: '护理', 1: '自理' };
    return map[type] || '未知类型';
  }
  // 工具函数：状态数字转文字
  function getStatusText(status) {
    const map = { 1: '正常状态', 2: '已外出', 3: '已退住' };
    return map[status] || '未知状态';
  }
  // 监听身份证号变化自动填充出生日期（登记和编辑）
  watch(() => ruleForm.idNum, (val) => {
    ruleForm.birthDate = getBirthDateFromIdNum(val);
  });
  watch(() => ruleForm2.idNum, (val) => {
    ruleForm2.birthDate = getBirthDateFromIdNum(val);
  });
  
  // 新增确认删除方法
  const confirmDelete = (index, row) => {
    ElMessageBox.confirm(
      `确定要删除客户: ${row.name} 吗？`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    ).then(() => {
      handleDelete(index, row);
    }).catch(() => {
      // 用户取消时静默处理，不抛出异常
    });
  };
  </script>
  
  <style scoped>
  .card-display-container {
    width: 96%;
    height: 476px;
    margin-top: 10px;
    background-color: white;
    box-shadow: 0 0 20px rgba(0, 0, 0, 0.1);
    padding: 10px;
    border-radius: 10px;
  }
  
  .customer-cards {
    display: flex;
    margin-right: 60px;
    justify-content: left;
  }
  
  .customer-card {
    width: 170px;
    height: 180px;
    margin-bottom: 20px;
    display: flex;
    margin-right: 60px;
    flex-direction: column;
    background: linear-gradient(135deg, #e8f8f5 0%, #f4fcfa 100%);
    border-radius: 8px;
    overflow: hidden;
  }
  
  .customer-image {
    width: 100%;
    height: 130px;
    object-fit: cover;
  }
  
  .customer-info {
    padding: 10px;
    text-align: center;
  }
  
  .nursing-card {
    background: linear-gradient(135deg, #eaf4fb 0%, #f0f6fa 100%);
  }
  
  .self-care-card {
    background: linear-gradient(135deg, #eaf4fb 0%, #f0f6fa 100%);
  }
  .pagination-container {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    padding: 30px 0; /* 可以根据需要调整内边距 */
    z-index: 100; /* 确保分页组件在页面顶部 */
    display: flex;
    justify-content: center; /* 居中显示 */
     background-color: #f5f5f5; /* 调整为稍微浅一些的白色 */
  }
  
  .search-container {
    background-color: #f5f5f5;
    border-radius: 4px;
    width: 100%;
  
  }
  
  .search-form {
    display: flex;
    width: 100%;
  }
  
  :deep(.el-form-item) {
    margin-right: 10px;
  }
  
  :deep(.el-input__inner),
  :deep(.el-select .el-input__inner),
  :deep(.el-date-editor .el-input__inner),
  :deep(.el-radio-group),
  :deep(.el-radio) {
    height: 25px !important;
    min-height: 25px !important;
    line-height: 25px !important;
    font-size: 15px;
  }
  
  :deep(.el-button) {
    margin-left: 10px;
    border-radius: 4px;
    font-size: 14px;
  }
  
  :deep(.el-button--primary) {
    background-color: #409EFF;
    color: white;
    border: none;
  }
  
  :deep(.el-button--primary:hover) {
    background-color: #66b1ff;
  }
  
  :deep(.el-button:hover) {
    opacity: 0.8;
  }
  
  :deep(.el-form-item__content) {
    display: flex;
    align-items: center;
  }
  
  /* 增加图标和文字的间距 */
  :deep(.el-button .el-icon) {
    margin-right: 10px;
  }
  
  /* 让登记按钮的颜色更显著 */
  .register-button {
    background-color: #3a8ee6 !important;
    margin-right: 100px;
    font-weight: bold;
  }
  
  .register-button:hover {
    background-color: #1e68c8 !important;
  }
  .avatar-uploader .el-upload {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    overflow: hidden;
  }
  
  .avatar-uploader .el-upload:hover {
    border-color: #409EFF;
  }
  
  .avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 178px;
    height: 178px;
    line-height: 178px;
    text-align: center;
  }
  
  .avatar {
    width: 200px;
    height: 200px;
    display: block;
  }
  
  /* 顶部操作区 */
  .customer-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 0 !important;
    margin-bottom: 4px;
    gap: 8px;
  }
  .toolbar-left, .toolbar-right {
    display: flex;
    align-items: center;
    gap: 8px;
  }
  .search-input {
    border-radius: 20px;
    width: 320px;
    height: 36px;
    font-size: 15px;
  }
  .search-btn, .reset-btn, .register-btn {
    border-radius: 20px;
    font-weight: bold;
    height: 36px;
    font-size: 14px;
    padding: 0 18px;
  }
  /* 分组按钮美化 */
  .filter-bar {
    display: flex;
    align-items: center;
    gap: 12px;
    margin: 16px 0 0 0;
  }
  .filter-group-card {
    background: #fafdff;
    border-radius: 18px;
    box-shadow: none;
    padding: 6px 16px 8px 16px;
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    min-width: 150px;
  }
  .filter-title {
    font-size: 13px;
    color: #8a99b3;
    margin-bottom: 2px;
    letter-spacing: 1px;
  }
  .filter-group {
    display: flex;
    gap: 8px;
  }
  .filter-divider {
    width: 100%;
    height: 1px;
    background: #eaeaea;
    margin: 12px 0 10px 0;
    border-radius: 1px;
  }
  .customer-list {
    width: 100%;
    display: grid;
    grid-template-columns: repeat(5, 1fr);
    gap: 24px;
    margin-top: 8px;
  }
  .customer-card {
    min-width: 0;
    min-height: 60px;
    border-radius: 16px;
    text-align: center;
    padding: 6px 0 4px 0;
    background: linear-gradient(135deg, #e8f8f5 0%, #f4fcfa 100%);
    box-shadow: 0 2px 8px rgba(64,158,255,0.08);
    display: flex;
    flex-direction: column;
    align-items: center;
    border: 2px solid transparent;
    justify-content: center;
    margin-left: 15px;
    position: relative;
  }
  .customer-card .delete-x {
    position: absolute;
    top: 8px;
    right: 12px;
    width: 22px;
    height: 22px;
    background: #fff;
    border-radius: 50%;
    color: #F56C6C;
    font-size: 18px;
    font-weight: bold;
    line-height: 22px;
    text-align: center;
    cursor: pointer;
    box-shadow: 0 1px 4px rgba(0,0,0,0.08);
    z-index: 2;
    transition: background 0.2s, color 0.2s;
    border: 1.5px solid #F56C6C;
    opacity: 0.85;
  }
  .customer-card .delete-x:hover {
    background: #F56C6C;
    color: #fff;
    opacity: 1;
  }
  .customer-card:hover { border: 2px solid #409EFF; }
  .customer-avatar { margin-bottom: 2px; width: 60px !important; height: 60px !important; }
  .user-name { font-size: 16px; font-weight: bold; margin: 2px 0 1px 0; }
  .user-phone { font-size: 14px; color: #888; margin-top: 6px; margin-bottom: 1px; display: flex; align-items: center; gap: 2px;}
  .user-bed { font-size: 14px; color: #409EFF; margin-top: 8px; margin-bottom: 4px; font-weight: 500;}
  /* 状态按钮样式 */
  .status-group .el-button {
    border-radius: 16px;
    font-weight: bold;
    background: #f0f2f5;
    color: #888;
    border: none;
  }
  .status-group .el-button.active { background: #409EFF; color: #fff; }
  .status-group .el-button.out.active { background: #E6A23C; color: #fff; }
  .status-group .el-button.leave.active { background: #F56C6C; color: #fff; }
  /* 类型按钮样式 */
  .type-group .type-btn {
    border-radius: 16px;
    font-weight: bold;
    background: #f0f2f5;
    color: #888;
    border: none;
  }
  .type-group .type-btn.active { background: #67C23A; color: #fff; }
  .type-group .type-btn.nurse.active { background: #409EFF; color: #fff; }
  .type-group .type-btn.self.active { background: #909399; color: #fff; }
  .pagination-wrapper { margin: 5px auto 0 auto; max-width: 420px; background: #f4f8ff; border-radius: 12px; padding: 8px 0; display: flex; justify-content: center; }
  .form-card {
    border-radius: 18px;
    box-shadow: 0 4px 24px rgba(64,158,255,0.10);
    padding: 32px 32px 18px 32px;
    background: #fff;
  }
  .step-form .el-form-item {
    margin-bottom: 18px;
  }
  .avatar-upload-area {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
  }
  .avatar-upload-row {
    display: flex;
    flex-direction: row;
    align-items: center;
    justify-content: center;
    gap: 0 12px;
  }
  .avatar-uploader {
    border: 2px dashed #409EFF;
    border-radius: 50%;
    width: 90px;
    height: 90px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 4px;
    position: relative;
    background: #fafdff;
    transition: border-color 0.2s;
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
  .avatar-upload-text {
    font-size: 14px;
    color: #8c939d;
    margin-top: 8px;
    text-align: center;
  }
  .avatar-preview {
    border-radius: 50%;
    width: 90px !important;
    height: 90px !important;
    object-fit: cover;
  }
  .step-footer {
    text-align: right;
    margin-top: 24px;
  }
  .register-dialog .el-dialog__body {
    padding: 0 0 18px 0 !important;
  }
  .edit-dialog .el-dialog__header {
    text-align: center;
    font-size: 22px;
    font-weight: bold;
    letter-spacing: 2px;
    padding-bottom: 8px;
  }
  .edit-dialog .el-dialog__body {
    padding: 24px 32px 12px 32px !important;
    background: #fafdff;
    border-radius: 18px;
  }
  .edit-dialog .el-form-item {
    margin-bottom: 18px;
  }
  .edit-dialog .el-input,
  .edit-dialog .el-select,
  .edit-dialog .el-date-picker {
    width: 100%;
  }
  .edit-dialog .el-form-item__label {
    font-weight: 500;
    color: #333;
    font-size: 15px;
  }
  .edit-dialog .el-form-item.is-required .el-form-item__label:before {
    color: #f56c6c;
    margin-right: 2px;
  }
  .edit-dialog .el-dialog__footer {
    text-align: right;
    padding: 12px 32px 18px 32px;
  }
  .edit-dialog .el-button {
    min-width: 80px;
    border-radius: 20px;
    font-weight: bold;
  }
  .edit-dialog .el-button--primary {
    background: #409EFF;
    border: none;
  }
  .edit-dialog .el-button--primary:hover {
    background: #66b1ff;
  }
  .edit-dialog .el-button--default {
    background: #f5f5f5;
  }
  .edit-avatar-preview {
    display: flex;
    flex-direction: column;
    align-items: center;
    margin-bottom: 8px;
  }
  .form-section-title {
    font-size: 16px;
    font-weight: bold;
    color: #409EFF;
    margin: 18px 0 8px 0;
    letter-spacing: 1px;
  }
  </style>