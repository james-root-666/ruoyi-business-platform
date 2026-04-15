<template>
  <el-form ref="wxappInfoForm" :model="info" label-width="170px">
    <el-row>
      <el-col :span="12">
        <el-form-item prop="getInjectName">
          <template #label>
            获取数据注入userid
            <el-tooltip content="小程序端获取数据注入userid的字段" placement="top">
              <el-icon><question-filled /></el-icon>
            </el-tooltip>
          </template>
          <el-select v-model="info.getInjectName" placeholder="请选择" clearable>
            <el-option
              v-for="(column, index) in info.columns"
              :key="index"
              :label="column.columnName + '：' + column.columnComment"
              :value="column.columnName"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-col>

      <el-col :span="12">
        <el-form-item prop="addInjectName">
          <template #label>
            添加数据注入userid
            <el-tooltip content="小程序端添加数据注入userid的字段" placement="top">
              <el-icon><question-filled /></el-icon>
            </el-tooltip>
          </template>
          <el-select v-model="info.addInjectName" placeholder="请选择" clearable>
            <el-option
              v-for="(column, index) in info.columns"
              :key="index"
              :label="column.columnName + '：' + column.columnComment"
              :value="column.columnName"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-col>

      <el-col :span="12">
        <el-form-item prop="removeInjectName">
          <template #label>
            删除数据注入userid
            <el-tooltip content="小程序端删除数据注入userid的字段" placement="top">
              <el-icon><question-filled /></el-icon>
            </el-tooltip>
          </template>
          <el-select v-model="info.removeInjectName" placeholder="请选择" clearable>
            <el-option
              v-for="(column, index) in info.columns"
              :key="index"
              :label="column.columnName + '：' + column.columnComment"
              :value="column.columnName"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-col>

      <el-col :span="12">
        <el-form-item prop="updateInjectName">
          <template #label>
            更新数据注入userid
            <el-tooltip content="小程序端更新数据注入userid的字段" placement="top">
              <el-icon><question-filled /></el-icon>
            </el-tooltip>
          </template>
          <el-select v-model="info.updateInjectName" placeholder="请选择" clearable>
            <el-option
              v-for="(column, index) in info.columns"
              :key="index"
              :label="column.columnName + '：' + column.columnComment"
              :value="column.columnName"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-col>
    </el-row>
  </el-form>
</template>

<script setup>
const props = defineProps({
  info: {
    type: Object,
    default: () => ({})
  },
  tables: {
    type: Array,
    default: () => []
  }
})
</script>
