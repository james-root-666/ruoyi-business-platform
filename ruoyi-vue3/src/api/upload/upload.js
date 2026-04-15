import request from '@/utils/request'
import { generateUUIDFileName } from '@/utils/util'


// 阿里云OSS获取签名
export function getAliyunOSSSignature() {
    return request({
        url: '/upload/aliyun/oss/v4/web/generate_signature',
        method: 'get'
    });
}

//定义项目名
export const projectName = "crmeb";

// 阿里云OSS上传文件
export function uploadAliyunOSS(file) {
    // 检查文件大小
    if (file.size > 52428800) {
        return Promise.reject(new Error('文件大小不能超过50MB'));
    }
    // 获取签名
    return getAliyunOSSSignature().then(data => {
        // 生成唯一文件名
        const fileName = generateUUIDFileName(file.name);
        // 构造 formData
        let formData = new FormData();
        formData.append("success_action_status", "200");
        formData.append("policy", data.policy);
        formData.append("x-oss-signature", data.signature);
        formData.append("x-oss-signature-version", "OSS4-HMAC-SHA256");
        formData.append("x-oss-credential", data.x_oss_credential);
        formData.append("x-oss-date", data.x_oss_date);
        formData.append("key", projectName + '/upload/' + fileName); // 使用生成的文件名
        formData.append("x-oss-security-token", data.security_token);
        formData.append("file", file); // file 必须为最后一个表单域
        // 返回一个包含文件名的 Promise
        return request({
            url: data.host,
            method: "POST",
            data: formData,
            headers: { 'Content-Type': 'multipart/form-data' }
        }).then(response => {
            // 请求成功后，返回响应和文件名
            return {
                response,
                fileName
            };
        });
    });
}