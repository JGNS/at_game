package com.gamexigua.watermelon.main.ui.dialog

import android.content.Context
import android.view.View
import com.blankj.utilcode.util.AppUtils
import com.blankj.utilcode.util.ClickUtils
import com.blankj.utilcode.util.FileUtils
import com.blankj.utilcode.util.PathUtils
import com.blankj.utilcode.util.ToastUtils
import com.hjq.toast.Toaster
import com.liulishuo.filedownloader.BaseDownloadTask
import com.liulishuo.filedownloader.FileDownloadSampleListener
import com.liulishuo.filedownloader.FileDownloader
import com.liulishuo.filedownloader.model.FileDownloadStatus
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.core.BasePopupView
import com.lxj.xpopup.core.CenterPopupView
import com.lxj.xpopup.interfaces.SimpleCallback
import com.gamexigua.watermelon.core.common.manage.SkipVersionManage
import com.gamexigua.watermelon.core.model.config.UpdateInfo
import com.gamexigua.watermelon.core.model.game.AppUpgrade
import com.gamexigua.watermelon.main.R
import com.gamexigua.watermelon.main.databinding.DialogUpdateNewBinding
import com.orhanobut.logger.Logger

/**
 * app 版本更新
 */
class AppUpdateDialog(context: Context, private val dataInfo: AppUpgrade) : CenterPopupView(context) {

    private lateinit var binding: DialogUpdateNewBinding

    private var downloadId = -1

    override fun getImplLayoutId(): Int {
        return R.layout.dialog_update_new
    }

    override fun onCreate() {
        FileDownloader.setup(context)

        binding = DialogUpdateNewBinding.bind(popupImplView)

        binding.tvAppVersion.text = "版本: ${dataInfo.version}"
        binding.tvUpdateInfo.text = dataInfo.content

        if (dataInfo.forceUpdate == 2) {
            binding.skipThisVersion.visibility = View.VISIBLE
            binding.imageClose.visibility = View.VISIBLE
        } else {
            binding.skipThisVersion.visibility = View.GONE
            binding.imageClose.visibility = View.GONE
        }

        ClickUtils.applyGlobalDebouncing(arrayOf(binding.imageClose, binding.skipThisVersion)) {
            dismissWith {
                SkipVersionManage.saveSkipVersion(dataInfo.version)
            }
        }

        ClickUtils.applyGlobalDebouncing(binding.updateNow) {
            if (downloadId != -1) {
                val downloadPath = getDownloadPath()
                val status = FileDownloader.getImpl().getStatus(downloadId, downloadPath)
                if (status == FileDownloadStatus.completed) {
                    // 开始安装
                    Logger.i("installApp:$downloadPath")
                    AppUtils.installApp(downloadPath)
                } else if (status == FileDownloadStatus.error) {
                    // 下载失败
                    startDownload()
                }
            } else {
                startDownload()
            }
        }
    }

    private fun startDownload() {
        val downloadPath = getDownloadPath()
        FileUtils.delete(downloadPath)

        downloadId = FileDownloader.getImpl()
            .create(dataInfo.downloadUrl)
            .setPath(downloadPath)
            .setListener(object : FileDownloadSampleListener() {
                override fun pending(task: BaseDownloadTask?, soFarBytes: Int, totalBytes: Int) {
                    binding.tvUpdateInfoProgress.text = "正在下载: ${0}%"
                    binding.updateNow.text = "正在下载中..."
                }

                override fun progress(task: BaseDownloadTask?, soFarBytes: Int, totalBytes: Int) {
                    val progress = ((soFarBytes.toFloat() / totalBytes.toFloat()) * 100).toInt()
                    binding.tvUpdateInfoProgress.text = "正在下载: ${progress}%"
                }

                override fun completed(task: BaseDownloadTask?) {
                    binding.tvUpdateInfoProgress.text = "下载完成"
                    binding.updateNow.text = "点击安装"
                    ToastUtils.showShort("下载成功")
                }

                override fun error(task: BaseDownloadTask?, e: Throwable?) {
                    binding.updateNow.text = "重新下载"
                    binding.tvUpdateInfoProgress.text = "下载失败"
                    Toaster.show("下载失败,请重试")
                }
            }).start()
    }

    private fun getDownloadPath(): String {
        val externalAppCachePath = PathUtils.getExternalAppCachePath()
        val path = "${externalAppCachePath}/download/update_app.apk"
        return path
    }

    override fun onDismiss() {
        super.onDismiss()
        if (downloadId != -1) {
            FileDownloader
                .getImpl()
                .pause(downloadId)
        }
    }

    companion object {
        fun show(context: Context, updateDataInfo: AppUpgrade, onDismiss: () -> Unit): AppUpdateDialog {
            return XPopup
                .Builder(context)
                .dismissOnTouchOutside(false)
                .dismissOnBackPressed(false)
                .setPopupCallback(object : SimpleCallback() {
                    override fun onDismiss(popupView: BasePopupView?) {
                        onDismiss()
                    }
                })
                .asCustom(AppUpdateDialog(context, updateDataInfo))
                .show() as AppUpdateDialog
        }
    }
}