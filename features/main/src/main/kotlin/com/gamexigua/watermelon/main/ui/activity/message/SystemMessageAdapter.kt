package com.gamexigua.watermelon.main.ui.activity.message

import android.content.Context
import android.graphics.Color
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.CircleCropTransformation
import com.blankj.utilcode.util.TimeUtils
import com.chad.library.adapter.base.BaseMultiItemAdapter
import com.gamexigua.watermelon.core.common.constant.toFeedbackPage
import com.gamexigua.watermelon.core.model.user.SystemMessage
import com.gamexigua.watermelon.core.res.R
import com.gamexigua.watermelon.main.databinding.ItemAccountOrderNotificationBinding
import com.gamexigua.watermelon.main.databinding.ItemGameDetailMessageLikeBinding
import com.gamexigua.watermelon.main.databinding.ItemGameDetailMessageReplyBinding
import com.gamexigua.watermelon.main.databinding.ItemMessageNotifyBinding
import com.gamexigua.watermelon.main.databinding.ItemProblemFeedbackNotificationBinding
import com.gamexigua.watermelon.main.databinding.ItemReceiveProblemFeedbackBinding
import java.util.Calendar


class SystemMessageAdapter(data: List<SystemMessage>) : BaseMultiItemAdapter<SystemMessage>(data) {

    class ItemMessageNotifyVH(val viewBinding: ItemMessageNotifyBinding) : RecyclerView.ViewHolder(viewBinding.root)
    class ItemReceiveProblemFeedbackVH(val viewBinding: ItemReceiveProblemFeedbackBinding) : RecyclerView.ViewHolder(viewBinding.root)
    class ItemProblemFeedbackNotificationVH(val viewBinding: ItemProblemFeedbackNotificationBinding) : RecyclerView.ViewHolder(viewBinding.root)
    class ItemAccountOrderNotifyVH(val viewBinding: ItemAccountOrderNotificationBinding) : RecyclerView.ViewHolder(viewBinding.root)
    class ItemGameDetailMessageReplyVH(val viewBinding: ItemGameDetailMessageReplyBinding) : RecyclerView.ViewHolder(viewBinding.root)
    class ItemGameDetailMessageLikeVH(val viewBinding: ItemGameDetailMessageLikeBinding) : RecyclerView.ViewHolder(viewBinding.root)

    init {
        addItemType(ITEM_MESSAGE_NOTIFY, object : OnMultiItemAdapterListener<SystemMessage, ItemMessageNotifyVH> {
            override fun onBind(holder: ItemMessageNotifyVH, position: Int, item: SystemMessage?) {
                onItemMessageType(holder, position, item)
            }

            override fun onCreate(context: Context, parent: ViewGroup, viewType: Int): ItemMessageNotifyVH {
                val viewBinding = ItemMessageNotifyBinding.inflate(LayoutInflater.from(context), parent, false)
                return ItemMessageNotifyVH(viewBinding)
            }
        }).addItemType(ITEM_RECEIVE_PROBLEM_FEEDBACK, object : OnMultiItemAdapterListener<SystemMessage, ItemReceiveProblemFeedbackVH> {
            override fun onBind(holder: ItemReceiveProblemFeedbackVH, position: Int, item: SystemMessage?) {
                onItemReceiveProblemFeedback(holder, position, item)
            }

            override fun onCreate(context: Context, parent: ViewGroup, viewType: Int): ItemReceiveProblemFeedbackVH {
                val viewBinding = ItemReceiveProblemFeedbackBinding.inflate(LayoutInflater.from(context), parent, false)
                return ItemReceiveProblemFeedbackVH(viewBinding)
            }

        }).addItemType(ITEM_PROBLEM_FEEDBACK_NOTIFICATION, object : OnMultiItemAdapterListener<SystemMessage, ItemProblemFeedbackNotificationVH> {
            override fun onBind(holder: ItemProblemFeedbackNotificationVH, position: Int, item: SystemMessage?) {
                onItemProblemFeedbackNotification(holder, item)
            }

            override fun onCreate(context: Context, parent: ViewGroup, viewType: Int): ItemProblemFeedbackNotificationVH {
                val viewBinding = ItemProblemFeedbackNotificationBinding.inflate(LayoutInflater.from(context), parent, false)
                return ItemProblemFeedbackNotificationVH(viewBinding)
            }
        }).addItemType(ITEM_ACCOUNT_ORDER_NOTIFY, object : OnMultiItemAdapterListener<SystemMessage, ItemAccountOrderNotifyVH> {
            override fun onBind(holder: ItemAccountOrderNotifyVH, position: Int, item: SystemMessage?) {
                onItemAccountOrderNotify(holder, item)
            }

            override fun onCreate(context: Context, parent: ViewGroup, viewType: Int): ItemAccountOrderNotifyVH {
                val viewBinding = ItemAccountOrderNotificationBinding.inflate(LayoutInflater.from(context), parent, false)
                return ItemAccountOrderNotifyVH(viewBinding)
            }

        }).addItemType(ITEM_GAME_DETAIL_MESSAGE_REPLY, object : OnMultiItemAdapterListener<SystemMessage, ItemGameDetailMessageReplyVH> {
            override fun onBind(holder: ItemGameDetailMessageReplyVH, position: Int, item: SystemMessage?) {
                onItemGameDetailMessageReply(holder, item)
            }

            override fun onCreate(context: Context, parent: ViewGroup, viewType: Int): ItemGameDetailMessageReplyVH {
                val viewBinding = ItemGameDetailMessageReplyBinding.inflate(LayoutInflater.from(context), parent, false)
                return ItemGameDetailMessageReplyVH(viewBinding)
            }
        }).addItemType(ITEM_GAME_DETAIL_MESSAGE_LIKE, object : OnMultiItemAdapterListener<SystemMessage, ItemGameDetailMessageLikeVH> {
            override fun onBind(holder: ItemGameDetailMessageLikeVH, position: Int, item: SystemMessage?) {
                onItemGameDetailMessageLike(holder, item)
            }

            override fun onCreate(context: Context, parent: ViewGroup, viewType: Int): ItemGameDetailMessageLikeVH {
                val viewBinding = ItemGameDetailMessageLikeBinding.inflate(LayoutInflater.from(context), parent, false)
                return ItemGameDetailMessageLikeVH(viewBinding)
            }

        }).onItemViewType { position, list ->
            list[position].msgType
        }
    }

    companion object {
        const val ITEM_MESSAGE_NOTIFY = 1
        const val ITEM_RECEIVE_PROBLEM_FEEDBACK = 2
        const val ITEM_PROBLEM_FEEDBACK_NOTIFICATION = 3
        const val ITEM_ACCOUNT_ORDER_NOTIFY = 4

        //  其他用户回复的消息
        const val ITEM_GAME_DETAIL_MESSAGE_REPLY = 5

        // 其他用户点赞的消息
        const val ITEM_GAME_DETAIL_MESSAGE_LIKE = 6
    }

    fun onItemMessageType(holder: ItemMessageNotifyVH, position: Int, item: SystemMessage?) {
        holder.viewBinding.tvStartTime.text = item?.pushTime
        if (item?.msgType == 0) {
            holder.viewBinding.cardViewMessage.visibility = ViewGroup.GONE
            holder.viewBinding.cardViewTypeMessage.visibility = ViewGroup.VISIBLE
            holder.viewBinding.tvMessageTypeDescription.text = item.content
            holder.viewBinding.tvMessageTypeTitle.text = item.title
        } else {
            holder.viewBinding.cardViewMessage.visibility = ViewGroup.VISIBLE
            holder.viewBinding.cardViewTypeMessage.visibility = ViewGroup.GONE

            if (!item?.imageUrl.isNullOrEmpty()) {
                holder.viewBinding.ivMessageIcon.visibility = ViewGroup.GONE
            } else {
                holder.viewBinding.ivMessageIcon.visibility = ViewGroup.VISIBLE

                holder.viewBinding.ivMessageIcon.apply {
                    visibility = View.VISIBLE
                    load(item?.imageUrl)
                }

                holder.viewBinding.tvMessageTitle.text = item?.title
                holder.viewBinding.tvMessageDescription.text = item?.content
            }
        }
    }

    private fun onItemReceiveProblemFeedback(holder: ItemReceiveProblemFeedbackVH, position: Int, item: SystemMessage?) {
        val style = SpannableStringBuilder()
        val s = "你反馈的问题已经提交给技术人员处理，预计3-5个工作日给出处理结果，若问题较为紧急，可点击此处联系客服>"
        style.append(s)
        style.setSpan(
            MyClickableSpan(),
            47,
            s.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        val foregroundColorSpan = ForegroundColorSpan(Color.parseColor("#0091FF"))
        style.setSpan(foregroundColorSpan, 47, s.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)

        holder.viewBinding.receiveProblemFeedback.apply {
            movementMethod = LinkMovementMethod.getInstance()
            text = style
        }
    }

    private fun onItemProblemFeedbackNotification(holder: ItemProblemFeedbackNotificationVH, item: SystemMessage?) {
        val pushTimeMillis = TimeUtils.string2Millis(item?.pushTime, "yyyy-MM-dd'T'HH:mm:ss")
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, 0)
        calendar.set(Calendar.DAY_OF_MONTH, 1)  //设置为1号,当前日期既为本月第一天
        calendar.set(Calendar.HOUR_OF_DAY, 0)   //将小时至0
        calendar.set(Calendar.MINUTE, 0)        //将分钟至0
        calendar.set(Calendar.SECOND, 0)        //将秒至0
        calendar.set(Calendar.MILLISECOND, 0)    //将毫秒至0

        // 今年第一天的零点的日期
        val yearFirstTime = calendar.timeInMillis

        if (pushTimeMillis > yearFirstTime) {
            // 说明是今年
            val millis2String = TimeUtils.millis2String(pushTimeMillis, "MM-dd HH:mm")
            holder.viewBinding.dateTime.text = millis2String
        } else {
            // 说明是去年
            val millis2String = TimeUtils.millis2String(pushTimeMillis, "yyyy-MM-dd HH:mm")
            holder.viewBinding.dateTime.text = millis2String
        }

        holder.viewBinding.resultDes.text = item?.content
    }

    private fun onItemAccountOrderNotify(holder: ItemAccountOrderNotifyVH, item: SystemMessage?) {
        val pushTimeMillis = TimeUtils.string2Millis(item?.pushTime, "yyyy-MM-dd'T'HH:mm:ss")
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, 0)
        calendar.set(Calendar.DAY_OF_MONTH, 1)  //设置为1号,当前日期既为本月第一天
        calendar.set(Calendar.HOUR_OF_DAY, 0)   //将小时至0
        calendar.set(Calendar.MINUTE, 0)        //将分钟至0
        calendar.set(Calendar.SECOND, 0)        //将秒至0
        calendar.set(Calendar.MILLISECOND, 0)    //将毫秒至0

        // 今年第一天的零点的日期
        val yearFirstTime = calendar.timeInMillis

        if (pushTimeMillis > yearFirstTime) {
            // 说明是今年
            val millis2String = TimeUtils.millis2String(pushTimeMillis, "MM-dd HH:mm")
            holder.viewBinding.dateTime.text = millis2String
        } else {
            // 说明是去年
            val millis2String = TimeUtils.millis2String(pushTimeMillis, "yyyy-MM-dd HH:mm")
            holder.viewBinding.dateTime.text = millis2String
        }

        holder.viewBinding.title.text = item?.title
        holder.viewBinding.resultDes.text = item?.content
    }

    private fun onItemGameDetailMessageReply(holder: ItemGameDetailMessageReplyVH, item: SystemMessage?) {
//        publicMessageUISetting(holder, messageNotyBean)

        holder.viewBinding.tvOtherUserReply.apply {
            text = item?.content
            setTextColor(ContextCompat.getColor(context, R.color.color_1c))
            textSize = 13f
        }

        holder.viewBinding.tvMyMessage.apply {
            text = item?.replyContent
            setTextColor(ContextCompat.getColor(context, R.color.color_87))
            textSize = 12f
        }

        holder.viewBinding.tvUserNameInfo.apply {
            text = "${item?.title}回复了我"
            setTextColor(ContextCompat.getColor(context, R.color.color_0d))
            textSize = 13f
        }

        if (item != null) {
            publicMessageUISetting(
                holder.viewBinding.dateTime,
                holder.viewBinding.viewRedPoint,
                holder.viewBinding.ivUserAvatar,
                item
            )
        }
    }

    private fun onItemGameDetailMessageLike(holder: ItemGameDetailMessageLikeVH, item: SystemMessage?) {
        if (item != null) {
            publicMessageUISetting(
                holder.viewBinding.dateTime,
                holder.viewBinding.viewRedPoint,
                holder.viewBinding.ivUserAvatar,
                item
            )


            // 如果点赞人数大于99人，则最多显示99
            val praiseNum = if (item.praiseNum >= 99) {
                99
            } else {
                // 默认人数需要+1
                item.praiseNum + 1
            }

            holder.viewBinding.tvUserNameInfo.apply {
                text = if (praiseNum < 1) {
                    "${item.title}赞了我"
                } else {
                    "${item.title}等${praiseNum}+人赞了我"
                }

                setTextColor(ContextCompat.getColor(context, R.color.color_0d))
                textSize = 13f
            }
        }
    }

    private fun publicMessageUISetting(
        dateTimeTextView: TextView,
        viewRedPoint: View,
        ivAvatar: ImageView,
        item: SystemMessage
    ) {
        val pushTimeMillis = TimeUtils.string2Millis(item.pushTime, "yyyy-MM-dd'T'HH:mm:ss")
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, 0)
        calendar.set(Calendar.DAY_OF_MONTH, 1)  //设置为1号,当前日期既为本月第一天
        calendar.set(Calendar.HOUR_OF_DAY, 0)   //将小时至0
        calendar.set(Calendar.MINUTE, 0)        //将分钟至0
        calendar.set(Calendar.SECOND, 0)        //将秒至0
        calendar.set(Calendar.MILLISECOND, 0)    //将毫秒至0

        // 今年第一天的零点的日期
        val yearFirstTime = calendar.timeInMillis

        if (pushTimeMillis > yearFirstTime) {
            // 说明是今年
            val millis2String = TimeUtils.millis2String(pushTimeMillis, "MM-dd HH:mm")
            dateTimeTextView.text = millis2String
        } else {
            // 说明是去年
            val millis2String = TimeUtils.millis2String(pushTimeMillis, "yyyy-MM-dd HH:mm")
            dateTimeTextView.text = millis2String
        }

        // 设置用户头像
        ivAvatar.load(item.userIcon) {
            transformations(CircleCropTransformation())
        }

        viewRedPoint.visibility = if (item.isRead == 0) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }


    inner class MyClickableSpan : ClickableSpan() {
        override fun onClick(widget: View) {
            toFeedbackPage()
        }

        override fun updateDrawState(ds: TextPaint) {
            super.updateDrawState(ds)
            ds.isUnderlineText = false
        }
    }
}