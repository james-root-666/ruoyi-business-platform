<template>
  <div class="upload-video">
    <el-upload
      action="#"
      :before-upload="handleBeforeUpload"
      :http-request="handleUpload"
      :file-list="fileList"
      :limit="limit"
      :on-exceed="handleExceed"
      :show-file-list="false"
      class="upload-video-uploader"
      ref="videoUpload"
      v-if="!disabled"
    >
      <!-- 上传按钮 -->
      <el-button type="primary" icon="VideoCamera">选取视频</el-button>
    </el-upload>
    <!-- 上传提示 -->
    <div class="el-upload__tip" v-if="showTip && !disabled">
      请上传
      <template v-if="fileSize"> 大小不超过 <b style="color: #f56c6c">{{ fileSize }}MB</b> </template>
      <template v-if="fileType"> 格式为 <b style="color: #f56c6c">{{ fileType.join("/") }}</b> </template>
      的视频
    </div>
    <!-- 视频列表 -->
    <transition-group ref="uploadVideoList" class="upload-video-list" name="el-fade-in-linear" tag="ul">
      <li :key="file.uid" class="upload-video-item" v-for="(file, index) in fileList">
        <video :src="file.url" controls class="video-preview"></video>
        <div class="video-actions">
          <el-link :href="file.url" :underline="false" target="_blank" type="primary">
            <span>{{ getFileName(file.name) }}</span>
          </el-link>
          <el-link :underline="false" @click="handleDelete(index)" type="danger" v-if="!disabled">删除</el-link>
        </div>
      </li>
    </transition-group>
  </div>
</template>

<script setup>
import { uploadAliyunOSS, getAliyunOSSSignature, projectName } from "@/api/upload/upload"
import Sortable from 'sortablejs'

const props = defineProps({
  modelValue: [String, Object, Array],
  // 数量限制
  limit: {
    type: Number,
    default: 1
  },
  // 大小限制(MB)
  fileSize: {
    type: Number,
    default: 50
  },
  // 文件类型
  fileType: {
    type: Array,
    default: () => ["mp4", "avi", "mov", "wmv", "flv", "mkv", "webm"]
  },
  // 是否显示提示
  isShowTip: {
    type: Boolean,
    default: true
  },
  // 禁用组件（仅查看视频）
  disabled: {
    type: Boolean,
    default: false
  },
  // 拖动排序
  drag: {
    type: Boolean,
    default: true
  }
})

const { proxy } = getCurrentInstance()
const emit = defineEmits()
const number = ref(0)
const uploadList = ref([])
const fileList = ref([])
const showTip = computed(
  () => props.isShowTip && (props.fileType || props.fileSize)
)

watch(() => props.modelValue, val => {
  if (val) {
    let temp = 1
    // 首先将值转为数组
    const list = Array.isArray(val) ? val : props.modelValue.split(',')
    // 然后将数组转为对象数组
    fileList.value = list.map(item => {
      if (typeof item === "string") {
        item = { name: item, url: item }
      }
      item.uid = item.uid || new Date().getTime() + temp++
      return item
    })
  } else {
    fileList.value = []
    return []
  }
},{ deep: true, immediate: true })

// 上传前校检格式和大小
function handleBeforeUpload(file) {
  // 校检文件类型
  if (props.fileType.length) {
    const fileName = file.name.split('.')
    const fileExt = fileName[fileName.length - 1].toLowerCase()
    const isTypeOk = props.fileType.map(t => t.toLowerCase()).indexOf(fileExt) >= 0
    if (!isTypeOk) {
      proxy.$modal.msgError(`文件格式不正确，请上传${props.fileType.join("/")}格式视频!`)
      return false
    }
  }
  // 校检文件名是否包含特殊字符
  if (file.name.includes(',')) {
    proxy.$modal.msgError('文件名不正确，不能包含英文逗号!')
    return false
  }
  // 校检文件大小
  if (props.fileSize) {
    const isLt = file.size / 1024 / 1024 < props.fileSize
    if (!isLt) {
      proxy.$modal.msgError(`上传视频大小不能超过 ${props.fileSize} MB!`)
      return false
    }
  }
  number.value++
  return true
}

// 自定义上传方法
async function handleUpload(options) {
  const file = options.file
  try {
    proxy.$modal.loading("正在上传视频...")
    
    // 获取签名
    const signatureData = await getAliyunOSSSignature()
    
    // 调用 uploadAliyunOSS 上传文件
    const result = await uploadAliyunOSS(file)
    
    proxy.$modal.closeLoading()
    
    // OSS 直传成功后，构建文件 URL
    const fileUrl = signatureData.host + '/' + projectName + '/upload/' + result.fileName
    uploadList.value.push({ name: file.name, url: fileUrl, uid: new Date().getTime() })
    uploadedSuccessfully()
  } catch (error) {
    // 上传失败时重置所有计数器，允许重新上传
    number.value = 0
    uploadList.value = []
    // 清理 el-upload 组件内部的文件列表
    if (proxy.$refs.videoUpload) {
      proxy.$refs.videoUpload.clearFiles()
    }
    proxy.$modal.closeLoading()
    proxy.$modal.msgError(error.message || "上传视频失败，请重试")
    console.error(error)
  }
}

// 文件个数超出
function handleExceed() {
  proxy.$modal.msgError(`上传视频数量不能超过 ${props.limit} 个!`)
}

// 删除视频
function handleDelete(index) {
  fileList.value.splice(index, 1)
  emit("update:modelValue", listToString(fileList.value))
}

// 上传结束处理
function uploadedSuccessfully() {
  if (number.value > 0 && uploadList.value.length === number.value) {
    fileList.value = fileList.value.filter(f => f.url !== undefined).concat(uploadList.value)
    uploadList.value = []
    number.value = 0
    emit("update:modelValue", listToString(fileList.value))
  }
}

// 获取文件名称
function getFileName(name) {
  if (name.lastIndexOf("/") > -1) {
    return name.slice(name.lastIndexOf("/") + 1)
  } else {
    return name
  }
}

// 对象转成指定字符串分隔
function listToString(list, separator) {
  let strs = ""
  separator = separator || ","
  for (let i in list) {
    if (list[i].url) {
      strs += list[i].url + separator
    }
  }
  return strs != '' ? strs.substr(0, strs.length - 1) : ''
}

// 初始化拖拽排序
onMounted(() => {
  if (props.drag && !props.disabled) {
    nextTick(() => {
      const element = proxy.$refs.uploadVideoList?.$el || proxy.$refs.uploadVideoList
      if (element) {
        Sortable.create(element, {
          ghostClass: 'video-upload-drag',
          onEnd: (evt) => {
            const movedItem = fileList.value.splice(evt.oldIndex, 1)[0]
            fileList.value.splice(evt.newIndex, 0, movedItem)
            emit('update:modelValue', listToString(fileList.value))
          }
        })
      }
    })
  }
})
</script>

<style scoped lang="scss">
.video-upload-drag {
  opacity: 0.5;
  background: #c8ebfb;
}
.upload-video-uploader {
  margin-bottom: 10px;
}
.upload-video-list {
  list-style: none;
  padding: 0;
  margin: 0;
}
.upload-video-item {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 10px;
  margin-bottom: 10px;
}
.video-preview {
  width: 100%;
  max-width: 400px;
  max-height: 300px;
  border-radius: 4px;
}
.video-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}
</style>
