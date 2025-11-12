#!/bin/bash

create_name="guozewen"
kind=1

apkPath="./app/build/vasdollyChannel/official.apk"

echo "-------------------------------------     开始构建apk包           -------------------------------------"
echo "-------------------------------------       kind: 7             -------------------------------------"
echo "-------------------------------------  create_name: guozewen    -------------------------------------"

# 清理构建缓存
./gradlew clean

# 构建渠道包
./gradlew channelRelease -Pchannels=official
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

# 使用 aapt 命令获取 versionCode 值
result=$(aapt dump badging "$apkPath" | grep versionCode)

versionCode=$(echo "$result" | grep -o "versionCode='[^']*'" | cut -d"'" -f2)

echo "-----------------------------------------------------------------------------------------------------"
echo "-----------------------------------------------------------------------------------------------------"
echo "                              versionCode is $versionCode"
echo "-----------------------------------------------------------------------------------------------------"
echo "-----------------------------------------------------------------------------------------------------"


if [[ ${versionCode//[0-9]} ]]; then
  echo "versionCode 不是一个正确的数字"
  exit 1
fi

## 使用变量传递参数
value=$(curl --location --request POST 'http://api-bs.dongyue66.cn/api/v1/cloud_pc/app/upload_app' \
  --form "version=$versionCode" \
  --form "create_name=$create_name" \
  --form "kind=$kind" \
  --form "file=@$apkPath")

echo "kind：$kind 上传结果: '$value'"