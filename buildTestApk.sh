#!/bin/bash

apkPath="./app/build/vasdollyChannel/test.apk"
api_key="fccdd627459e3e41075407d62d5379a4"

echo "-------------------------------------     开始构建apk包           -------------------------------------"
echo "-------------------------------------       kind: 7             -------------------------------------"
echo "-------------------------------------  create_name: guozewen    -------------------------------------"

# 清理构建缓存
./gradlew clean

# 构建渠道包
./gradlew channelRelease -Pchannels=test
buildStatus=$?

if [ $buildStatus -ne 0 ]; then
  echo "-------------------------------------apk构建失败-------------------------------------"
  exit 1
fi

# 检查文件是否存在
if [ ! -f "$apkPath" ]; then
  echo "-------------------------------------apk文件不存在-------------------------------------"
  exit 1
fi

# 上传 APK 到蒲公英
# ---------------------------------------------------------------
# functions
# ---------------------------------------------------------------

log() {
    echo "[$(date +'%Y-%m-%d %H:%M:%S')] $*"
}

logTitle() {
    log "-------------------------------- $* --------------------------------"
}

execCommand() {
    log "$@"
    result=$(eval $@)
}

# ---------------------------------------------------------------
# 获取上传凭证
# ---------------------------------------------------------------

logTitle "获取上传凭证"

command="curl -s"
command="${command} --form-string '_api_key=${api_key}'"
command="${command} --form-string 'buildType=apk'"
command="${command} http://www.pgyer.com/apiv2/app/getCOSToken"
execCommand $command

[[ "${result}" =~ \"endpoint\":\"([\:\_\.\/\\A-Za-z0-9\-]+)\" ]] && endpoint=`echo ${BASH_REMATCH[1]} | sed 's!\\\/!/!g'`
[[ "${result}" =~ \"key\":\"([\.a-z0-9]+)\" ]] && key=`echo ${BASH_REMATCH[1]}`
[[ "${result}" =~ \"signature\":\"([\=\&\_\;A-Za-z0-9\-]+)\" ]] && signature=`echo ${BASH_REMATCH[1]}`
[[ "${result}" =~ \"x-cos-security-token\":\"([\_A-Za-z0-9\-]+)\" ]] && x_cos_security_token=`echo ${BASH_REMATCH[1]}`

if [ -z "$key" ] || [ -z "$signature" ] || [ -z "$x_cos_security_token" ] || [ -z "$endpoint" ]; then
    log "获取上传凭证失败"
    exit 1
fi

# ---------------------------------------------------------------
# 上传文件
# ---------------------------------------------------------------

logTitle "上传文件"

file_name=${apkPath##*/}

execCommand "curl -s -o /dev/null -w '%{http_code}' \
--form-string 'key=${key}' \
--form-string 'signature=${signature}' \
--form-string 'x-cos-security-token=${x_cos_security_token}' \
--form-string 'x-cos-meta-file-name=${file_name}' \
-F 'file=@${apkPath}' ${endpoint}"

if [ $result -ne 204 ]; then # if http code != 204, upload failed
    log "上传失败"
    exit 1
fi

# ---------------------------------------------------------------
# 检查上传结果
# ---------------------------------------------------------------

logTitle "检查上传结果"

for i in {1..60}; do
    execCommand "curl -s http://www.pgyer.com/apiv2/app/buildInfo?_api_key=${api_key}\&buildKey=${key}"
    [[ "${result}" =~ \"code\":([0-9]+) ]] && code=`echo ${BASH_REMATCH[1]}`
    if [ $code -eq 0 ]; then
        echo $result
        break
    else
        sleep 1
    fi
done

echo "-------------------------------------上传成功-------------------------------------"