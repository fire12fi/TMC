<template>
    <div style="margin: 20px auto; width: 85%; min-height: 90vh">
        <!-- 表格内容 -->
        <el-card>
            <div style="margin-bottom: 15px">
                <!-- 1. 修改：中药ID 改为 中药名称，type去掉number -->
                <el-input style="width: 250px; margin: 0 10px" placeholder="中药名称" v-model="medicineName" ></el-input>
                <el-input style="width: 250px; margin: 0 10px" placeholder="资质类型" v-model="qualType"></el-input>
                <el-button type="success" plain @click="load(1)" style="height: 40px; font-size: 16px">查询</el-button>
                <el-button type="info" plain @click="reset" style="height: 40px; font-size: 16px">重置</el-button>
                <el-button type="primary" plain @click="addQualification" style="height: 40px; font-size: 16px">新增资质</el-button>
            </div>
            <el-table :data="tableData" stripe>
                <el-table-column prop="id" label="资质ID" :show-overflow-tooltip="true" width="100">
                </el-table-column>
                <el-table-column prop="medicineName" label="中药名称" :show-overflow-tooltip="true" width="120">
                </el-table-column>
                <el-table-column prop="qualType" label="资质类型" :show-overflow-tooltip="true" width="160">
                </el-table-column>
                <el-table-column prop="qualCode" label="资质编号" :show-overflow-tooltip="true" width="220">
                </el-table-column>
                <el-table-column prop="issueOrg" label="发证机构" :show-overflow-tooltip="true" width="200">
                </el-table-column>
                <el-table-column prop="validStart" label="有效期开始" :show-overflow-tooltip="true" width="150">
                </el-table-column>
                <el-table-column prop="validEnd" label="有效期结束" :show-overflow-tooltip="true" width="150">
                    <template v-slot="scope">
                        <span :style="{color: new Date(scope.row.validEnd) < new Date() ? 'red' : 'black'}">
                            {{scope.row.validEnd}}
                        </span>
                    </template>
                </el-table-column>
                <el-table-column prop="qualFileUrl" label="资质文件" :show-overflow-tooltip="true" width="150">
                    <template v-slot="scope">
                        <el-link v-if="scope.row.qualFileUrl" :href="scope.row.qualFileUrl" target="_blank" :underline="false">预览</el-link>
                        <span v-else>无</span>
                    </template>
                </el-table-column>
                <el-table-column label="操作" align="center" width="250">
                    <template v-slot="scope">
                        <el-button size="mini" type="primary" plain @click="editQualification(scope.row)">修改</el-button>
                        <el-button size="mini" type="danger" plain @click="del(scope.row.id)">删除</el-button>
                    </template>
                </el-table-column>
            </el-table>

            <div style="margin: 15px 0">
                <el-pagination
                    background
                    @size-change="handleSizeChange"
                    @current-change="handleCurrentChange"
                    :current-page="pageNum"
                    :page-sizes="[5, 10, 20, 50]"
                    :page-size="pageSize"
                    layout="total, sizes, prev, pager, next, jumper"
                    :total="total">
                </el-pagination>
            </div>
        </el-card>

        <!-- 新增/修改弹窗 -->
        <el-dialog
            :title="isAdd ? '新增资质' : '修改资质'"
            :visible.sync="dialogVisible"
            width="600px"
            :close-on-click-modal="false"
            :close-on-press-escape="false"
        >
            <el-form :model="editForm" label-width="120px" :rules="editRules" ref="editFormRef" size="medium">
                <el-form-item label="中药ID" prop="medicineId">
                    <el-input v-model="editForm.medicineId" type="number" placeholder="请输入中药ID"></el-input>
                </el-form-item>
                <el-form-item label="资质类型" prop="qualType">
                    <el-select v-model="editForm.qualType" placeholder="请选择资质类型" style="width: 100%">
                        <el-option label="产地备案证书" value="产地备案证书"></el-option>
                        <el-option label="检验报告" value="检验报告"></el-option>
                        <el-option label="GMP证书" value="GMP证书"></el-option>
                        <el-option label="进口药材通关单" value="进口药材通关单"></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="资质编号" prop="qualCode">
                    <el-input v-model="editForm.qualCode" placeholder="请输入资质编号"></el-input>
                </el-form-item>
                <el-form-item label="发证机构" prop="issueOrg">
                    <el-input v-model="editForm.issueOrg" placeholder="请输入发证机构"></el-input>
                </el-form-item>
                <el-form-item label="有效期开始" prop="validStart">
                    <el-date-picker v-model="editForm.validStart" type="date" placeholder="选择开始日期" format="yyyy-MM-dd" value-format="yyyy-MM-dd" style="width: 100%"></el-date-picker>
                </el-form-item>
                <el-form-item label="有效期结束" prop="validEnd">
                    <el-date-picker v-model="editForm.validEnd" type="date" placeholder="选择结束日期" format="yyyy-MM-dd" value-format="yyyy-MM-dd" style="width: 100%"></el-date-picker>
                </el-form-item>
                <el-form-item label="资质文件URL" prop="qualFileUrl">
                    <el-input v-model="editForm.qualFileUrl" placeholder="请输入文件URL（图片/PDF）"></el-input>
                </el-form-item>
            </el-form>
            <template v-slot:footer>
                <el-button @click="dialogVisible = false">取消</el-button>
                <el-button type="primary" @click="submitEdit">确认{{isAdd ? '新增' : '修改'}}</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script>
export default {
    name: "QualificationManager",
    data() {
        return {
            tableData: [],
            pageNum: 1,
            pageSize: 10,
            // 2. 修改：medicineId 改为 medicineName
            medicineName: '',
            qualType: '',
            total: 0,
            user: JSON.parse(localStorage.getItem('user') || '{}'),
            // 弹窗相关
            dialogVisible: false,
            isAdd: true,
            editForm: {
                id: '',
                medicineId: '',
                medicineName: '',
                qualType: '',
                qualCode: '',
                issueOrg: '',
                validStart: '',
                validEnd: '',
                qualFileUrl: '',
                createDate: '',
                userId: ''
            },
            editRules: {
                medicineId: [
                    { required: true, message: '请输入中药ID', trigger: 'blur' },
                    { type: 'number', message: '中药ID必须为数字', trigger: 'blur' }
                ],
                qualType: [
                    { required: true, message: '请选择资质类型', trigger: 'change' }
                ],
                qualCode: [
                    { required: true, message: '请输入资质编号', trigger: 'blur' }
                ],
                issueOrg: [
                    { required: true, message: '请输入发证机构', trigger: 'blur' }
                ],
                validStart: [
                    { required: true, message: '请选择有效期开始', trigger: 'change' }
                ],
                validEnd: [
                    { required: true, message: '请选择有效期结束', trigger: 'change' },
                    { validator: this.checkEndDate, trigger: 'change' }
                ]
            }
        }
    },
    created() {
        this.load()
    },
    methods: {
        checkEndDate(rule, value, callback) {
            if (this.editForm.validStart && value) {
                if (new Date(value) < new Date(this.editForm.validStart)) {
                    callback(new Error('结束日期不能早于开始日期'))
                } else {
                    callback()
                }
            } else {
                callback()
            }
        },
        load(pageNum) {
            if (pageNum) this.pageNum = pageNum
            this.$request.get('/qualification/selectPage', {
                params: {
                    pageNum: this.pageNum,
                    pageSize: this.pageSize,
                    // 3. 修改：medicineId 改为 medicineName
                    medicineName: this.medicineName,
                    qualType: this.qualType,
                }
            }).then(res => {
                this.tableData = res.data?.records || []
                this.total = res.data?.total || 0
            })
        },
        addQualification() {
            this.isAdd = true
            this.editForm = {
                id: '',
                medicineId: '',
                qualType: '',
                qualCode: '',
                issueOrg: '',
                validStart: '',
                validEnd: '',
                qualFileUrl: '',
                createDate: new Date().toLocaleDateString().replace(/\//g, '-'),
                userId: this.user.id || 1
            }
            this.$nextTick(() => {
                if (this.$refs.editFormRef) {
                    this.$refs.editFormRef.resetFields()
                }
                this.dialogVisible = true
            })
        },
        editQualification(row) {
            this.isAdd = false
            this.editForm = { ...row }
            this.$nextTick(() => {
                if (this.$refs.editFormRef) {
                    this.$refs.editFormRef.resetFields()
                }
                this.dialogVisible = true
            })
        },
        submitEdit() {
            if (!this.$refs.editFormRef) {
                this.$notify.error({
                    title: '错误',
                    message: '表单加载异常，请重试',
                    showClose: false,
                    duration: 2000
                });
                return;
            }
            this.$refs.editFormRef.validate((valid) => {
                if (!valid) return
                if (this.isAdd) {
                    this.$request.post('/qualification/add', this.editForm).then(res => {
                        this.handleSubmitResult(res)
                    })
                } else {
                    this.$request.put('/qualification/update', this.editForm).then(res => {
                        this.handleSubmitResult(res)
                    })
                }
            })
        },
        handleSubmitResult(res) {
            // 关键修改：把 '200' 改为 200（去掉引号，匹配后端返回的数字类型）
            if (res.code === 200) {
                this.$notify.success({
                    title: '成功',
                    message: this.isAdd ? '新增成功' : '修改成功',
                    showClose: false,
                    duration: 2000
                });
                this.dialogVisible = false
                this.load()
            } else {
                this.$notify.error({
                    title: '失败',
                    message: res.msg || (this.isAdd ? '新增失败' : '修改失败'),
                    showClose: false,
                    duration: 2000
                });
            }
        },
        del(id) {
            this.$confirm('您确认删除该资质吗？', '确认删除', { type: "warning" }).then(() => {
                this.$request.delete('/qualification/delete?id=' + id).then(res => {
                    if (res.code === 200) {
                        this.$notify.success({ title: '成功', message: '删除成功', showClose: false, duration: 2000 });
                        this.load(1)
                    } else {
                        this.$notify.error({ title: '失败', message: res.msg, showClose: false, duration: 2000 });
                    }
                })
            }).catch(() => {})
        },
        reset() {
            // 4. 修改：medicineId 改为 medicineName
            this.medicineName = ''
            this.qualType = ''
            this.load(1)
        },
        handleCurrentChange(pageNum) {
            this.pageNum = pageNum
            this.load()
        },
        handleSizeChange(pageSize) {
            this.pageSize = pageSize
            this.load(1)
        },
    },
}
</script>

<style scoped>
::v-deep(.el-table .cell) {
    font-size: 15px;
}
::v-deep(.el-pagination .el-pager li) {
    font-size: 15px;
}
::v-deep(.el-form-item__label) {
    font-size: 16px;
}
::v-deep(.el-button--mini) {
    font-size: 14px;
}
</style>