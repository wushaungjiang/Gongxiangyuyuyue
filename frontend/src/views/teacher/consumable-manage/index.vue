<template>
  <div class="consumable-manage">
    <el-card>
      <div style="margin-bottom: 20px">
        <el-button type="primary" @click="handleAdd">新增耗材</el-button>
        <el-button type="success" @click="handleStockIn">入库</el-button>
        <el-button type="warning" @click="handleStockOut">出库</el-button>
      </div>

      <!-- 搜索区域 -->
      <el-form :model="searchForm" inline style="margin-bottom: 20px">
        <el-form-item label="耗材名称">
          <el-input v-model="searchForm.name" placeholder="请输入耗材名称" clearable />
        </el-form-item>
        <el-form-item label="耗材分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择" clearable>
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="库存状态">
          <el-select v-model="searchForm.stockStatus" placeholder="请选择" clearable>
            <el-option label="正常" value="NORMAL" />
            <el-option label="库存不足" value="LOW" />
            <el-option label="已缺货" value="OUT_OF_STOCK" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 库存预警提示 -->
      <el-alert 
        v-if="warningList.length > 0"
        :title="`有 ${warningList.length} 种耗材库存不足，请及时补充`"
        type="warning"
        :closable="false"
        style="margin-bottom: 20px"
      >
        <template #default>
          <div>
            <span v-for="(item, index) in warningList" :key="item.id">
              {{ item.name }}（当前库存：{{ item.stock }}，预警阈值：{{ item.warningThreshold }}）
              <span v-if="index < warningList.length - 1">、</span>
            </span>
          </div>
        </template>
      </el-alert>

      <!-- 耗材列表 -->
      <el-table :data="consumableList" v-loading="loading" border>
        <el-table-column prop="name" label="耗材名称" />
        <el-table-column prop="categoryName" label="分类" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="stock" label="当前库存" width="100">
          <template #default="{ row }">
            <el-tag :type="getStockType(row)">{{ row.stock }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="warningThreshold" label="预警阈值" width="100" />
        <el-table-column prop="maxReserveQuantity" label="单次最大预约量" width="120" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'AVAILABLE'" type="success">可用</el-tag>
            <el-tag v-else type="info">停用</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="info" size="small" @click="handleViewLog(row)">库存记录</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
        style="margin-top: 20px"
      />
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑耗材' : '新增耗材'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="耗材名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入耗材名称" />
        </el-form-item>
        <el-form-item label="耗材分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择" style="width: 100%">
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="规格型号" prop="specification">
          <el-input v-model="form.specification" placeholder="请输入规格型号" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="form.unit" placeholder="请输入单位" />
        </el-form-item>
        <el-form-item label="预警阈值" prop="warningThreshold">
          <el-input-number v-model="form.warningThreshold" :min="0" />
        </el-form-item>
        <el-form-item label="单次最大预约量" prop="maxReserveQuantity">
          <el-input-number v-model="form.maxReserveQuantity" :min="1" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio value="AVAILABLE">可用</el-radio>
            <el-radio value="UNAVAILABLE">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 入库弹窗 -->
    <el-dialog v-model="stockInDialogVisible" title="耗材入库" width="500px">
      <el-form :model="stockInForm" :rules="stockInRules" ref="stockInFormRef" label-width="100px">
        <el-form-item label="耗材" prop="consumableId">
          <el-select v-model="stockInForm.consumableId" placeholder="请选择耗材" filterable style="width: 100%">
            <el-option v-for="item in consumableList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入库数量" prop="quantity">
          <el-input-number v-model="stockInForm.quantity" :min="1" />
        </el-form-item>
        <el-form-item label="入库类型" prop="type">
          <el-select v-model="stockInForm.type" placeholder="请选择" style="width: 100%">
            <el-option label="采购入库" value="PURCHASE" />
            <el-option label="归还入库" value="RETURN" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="stockInForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockInDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitStockIn" :loading="submittingStockIn">确定</el-button>
      </template>
    </el-dialog>

    <!-- 出库弹窗 -->
    <el-dialog v-model="stockOutDialogVisible" title="耗材出库" width="500px">
      <el-form :model="stockOutForm" :rules="stockOutRules" ref="stockOutFormRef" label-width="100px">
        <el-form-item label="耗材" prop="consumableId">
          <el-select v-model="stockOutForm.consumableId" placeholder="请选择耗材" filterable style="width: 100%">
            <el-option v-for="item in consumableList" :key="item.id" :label="`${item.name}（库存：${item.stock}）`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="出库数量" prop="quantity">
          <el-input-number v-model="stockOutForm.quantity" :min="1" />
        </el-form-item>
        <el-form-item label="出库类型" prop="type">
          <el-select v-model="stockOutForm.type" placeholder="请选择" style="width: 100%">
            <el-option label="领用出库" value="USE" />
            <el-option label="报废出库" value="SCRAP" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="stockOutForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockOutDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitStockOut" :loading="submittingStockOut">确定</el-button>
      </template>
    </el-dialog>

    <!-- 库存记录弹窗 -->
    <el-dialog v-model="logDialogVisible" title="库存记录" width="800px">
      <el-table :data="stockLogList" v-loading="logLoading" border>
        <el-table-column prop="createTime" label="时间" width="160" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.type === 'PURCHASE'" type="success">采购入库</el-tag>
            <el-tag v-else-if="row.type === 'RETURN'" type="info">归还入库</el-tag>
            <el-tag v-else-if="row.type === 'USE'" type="warning">领用出库</el-tag>
            <el-tag v-else-if="row.type === 'SCRAP'" type="danger">报废出库</el-tag>
            <el-tag v-else>其他</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="100">
          <template #default="{ row }">
            <span :style="{ color: row.quantity > 0 ? '#67c23a' : '#f56c6c' }">
              {{ row.quantity > 0 ? '+' : '' }}{{ row.quantity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="beforeStock" label="变动前库存" width="100" />
        <el-table-column prop="afterStock" label="变动后库存" width="100" />
        <el-table-column prop="operatorName" label="操作人" width="100" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getConsumableList, 
  createConsumable, 
  updateConsumable, 
  deleteConsumable,
  getConsumableWarning
} from '@/api/consumable'
import { getCategoryList } from '@/api/category'
import { stockIn, stockOut, getStockLog } from '@/api/consumableReservation'

export default {
  name: 'ConsumableManage',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const submittingStockIn = ref(false)
    const submittingStockOut = ref(false)
    const logLoading = ref(false)
    const consumableList = ref([])
    const categoryList = ref([])
    const warningList = ref([])
    const stockLogList = ref([])
    const dialogVisible = ref(false)
    const stockInDialogVisible = ref(false)
    const stockOutDialogVisible = ref(false)
    const logDialogVisible = ref(false)
    const isEdit = ref(false)
    const formRef = ref(null)
    const stockInFormRef = ref(null)
    const stockOutFormRef = ref(null)
    const currentConsumable = ref(null)

    const searchForm = reactive({
      name: '',
      categoryId: '',
      stockStatus: ''
    })

    const pagination = reactive({
      page: 1,
      size: 10,
      total: 0
    })

    const form = reactive({
      name: '',
      categoryId: '',
      specification: '',
      unit: '',
      warningThreshold: 10,
      maxReserveQuantity: 100,
      status: 'AVAILABLE',
      remark: ''
    })

    const rules = {
      name: [{ required: true, message: '请输入耗材名称', trigger: 'blur' }],
      categoryId: [{ required: true, message: '请选择耗材分类', trigger: 'change' }],
      unit: [{ required: true, message: '请输入单位', trigger: 'blur' }],
      warningThreshold: [{ required: true, message: '请输入预警阈值', trigger: 'change' }]
    }

    const stockInForm = reactive({
      consumableId: '',
      quantity: 1,
      type: 'PURCHASE',
      remark: ''
    })

    const stockInRules = {
      consumableId: [{ required: true, message: '请选择耗材', trigger: 'change' }],
      quantity: [{ required: true, message: '请输入入库数量', trigger: 'change' }],
      type: [{ required: true, message: '请选择入库类型', trigger: 'change' }]
    }

    const stockOutForm = reactive({
      consumableId: '',
      quantity: 1,
      type: 'USE',
      remark: ''
    })

    const stockOutRules = {
      consumableId: [{ required: true, message: '请选择耗材', trigger: 'change' }],
      quantity: [{ required: true, message: '请输入出库数量', trigger: 'change' }],
      type: [{ required: true, message: '请选择出库类型', trigger: 'change' }]
    }

    const getStockType = (row) => {
      if (row.stock <= 0) return 'danger'
      if (row.stock <= row.warningThreshold) return 'warning'
      return 'success'
    }

    const loadData = async () => {
      loading.value = true
      try {
        const res = await getConsumableList({
          pageNum: pagination.page,
          pageSize: pagination.size,
          ...searchForm
        })
        consumableList.value = res.data.content
        pagination.total = res.data.totalElements
      } catch (error) {
        ElMessage.error('加载数据失败')
      } finally {
        loading.value = false
      }
    }

    const loadCategoryList = async () => {
      try {
        const res = await getCategoryList({ type: 'CONSUMABLE' })
        categoryList.value = res.data
      } catch (error) {
        console.error('加载分类失败', error)
      }
    }

    const loadWarningList = async () => {
      try {
        const res = await getConsumableWarning()
        warningList.value = res.data
      } catch (error) {
        console.error('加载预警信息失败', error)
      }
    }

    const handleSearch = () => {
      pagination.page = 1
      loadData()
    }

    const handleReset = () => {
      searchForm.name = ''
      searchForm.categoryId = ''
      searchForm.stockStatus = ''
      handleSearch()
    }

    const handleAdd = () => {
      isEdit.value = false
      Object.assign(form, {
        name: '',
        categoryId: '',
        specification: '',
        unit: '',
        warningThreshold: 10,
        maxReserveQuantity: 100,
        status: 'AVAILABLE',
        remark: ''
      })
      dialogVisible.value = true
    }

    const handleEdit = (row) => {
      isEdit.value = true
      currentConsumable.value = row
      Object.assign(form, row)
      dialogVisible.value = true
    }

    const submitForm = async () => {
      await formRef.value.validate()
      
      submitting.value = true
      try {
        if (isEdit.value) {
          await updateConsumable(currentConsumable.value.id, form)
          ElMessage.success('更新成功')
        } else {
          await createConsumable(form)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadData()
        loadWarningList()
      } catch (error) {
        ElMessage.error(error.message || '操作失败')
      } finally {
        submitting.value = false
      }
    }

    const handleDelete = async (row) => {
      await ElMessageBox.confirm('确定要删除该耗材吗？', '提示', {
        type: 'warning'
      })
      
      try {
        await deleteConsumable(row.id)
        ElMessage.success('删除成功')
        loadData()
      } catch (error) {
        ElMessage.error('删除失败')
      }
    }

    const handleStockIn = () => {
      Object.assign(stockInForm, {
        consumableId: '',
        quantity: 1,
        type: 'PURCHASE',
        remark: ''
      })
      stockInDialogVisible.value = true
    }

    const submitStockIn = async () => {
      await stockInFormRef.value.validate()
      
      submittingStockIn.value = true
      try {
        await stockIn(stockInForm)
        ElMessage.success('入库成功')
        stockInDialogVisible.value = false
        loadData()
        loadWarningList()
      } catch (error) {
        ElMessage.error(error.message || '入库失败')
      } finally {
        submittingStockIn.value = false
      }
    }

    const handleStockOut = () => {
      Object.assign(stockOutForm, {
        consumableId: '',
        quantity: 1,
        type: 'USE',
        remark: ''
      })
      stockOutDialogVisible.value = true
    }

    const submitStockOut = async () => {
      await stockOutFormRef.value.validate()
      
      submittingStockOut.value = true
      try {
        await stockOut(stockOutForm)
        ElMessage.success('出库成功')
        stockOutDialogVisible.value = false
        loadData()
        loadWarningList()
      } catch (error) {
        ElMessage.error(error.message || '出库失败')
      } finally {
        submittingStockOut.value = false
      }
    }

    const handleViewLog = async (row) => {
      currentConsumable.value = row
      logLoading.value = true
      logDialogVisible.value = true
      try {
        const res = await getStockLog(row.id)
        stockLogList.value = res.data
      } catch (error) {
        ElMessage.error('加载库存记录失败')
      } finally {
        logLoading.value = false
      }
    }

    onMounted(() => {
      loadData()
      loadCategoryList()
      loadWarningList()
    })

    return {
      loading,
      submitting,
      submittingStockIn,
      submittingStockOut,
      logLoading,
      consumableList,
      categoryList,
      warningList,
      stockLogList,
      dialogVisible,
      stockInDialogVisible,
      stockOutDialogVisible,
      logDialogVisible,
      isEdit,
      formRef,
      stockInFormRef,
      stockOutFormRef,
      currentConsumable,
      searchForm,
      pagination,
      form,
      rules,
      stockInForm,
      stockInRules,
      stockOutForm,
      stockOutRules,
      getStockType,
      loadData,
      handleSearch,
      handleReset,
      handleAdd,
      handleEdit,
      submitForm,
      handleDelete,
      handleStockIn,
      submitStockIn,
      handleStockOut,
      submitStockOut,
      handleViewLog
    }
  }
}
</script>

<style scoped>
.consumable-manage {
  padding: 20px;
}
</style>