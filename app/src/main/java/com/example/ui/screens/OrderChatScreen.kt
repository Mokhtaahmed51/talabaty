package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.OrderMessage
import com.example.data.model.OrderStatus
import com.example.data.model.SofraOrder
import com.example.data.model.UserRole
import com.example.ui.components.SofraEmptyState
import com.example.ui.components.SofraTopHeader
import com.example.ui.state.UiState
import com.example.ui.theme.SofraCard
import com.example.ui.theme.SofraCream
import com.example.ui.theme.SofraInk
import com.example.ui.theme.SofraOlive
import com.example.ui.theme.SofraOliveSoft
import com.example.ui.theme.SofraSand
import com.example.ui.theme.SofraSandDark
import com.example.ui.theme.SofraSlate
import com.example.ui.theme.SofraTerracotta

@Composable
fun OrderChatScreen(
    order: SofraOrder?,
    currentUserId: String,
    messagesState: UiState<List<OrderMessage>>,
    onSendMessage: (SofraOrder, String) -> Unit,
    onBack: () -> Unit
) {
    var messageText by remember { mutableStateOf("") }
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val quickReplies = listOf(
        "أنا في الطريق الآن",
        "وصلت عند الباب",
        "شكراً جزيلاً!"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SofraCream)
            .navigationBarsPadding()
            .imePadding()
    ) {
        val partnerTitle = when {
            order == null -> "محادثة الطلب"
            currentUserId == order.customerId -> order.courierName ?: order.kitchenName
            else -> order.customerName
        }
        val subtitle = if (order != null) {
            "طلب #${order.orderNumber} • ${OrderStatus.fromKey(order.status).labelAr}"
        } else null

        SofraTopHeader(
            title = partnerTitle,
            subtitle = subtitle,
            onBack = onBack
        )

        if (order == null) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                SofraEmptyState(
                    icon = Icons.Default.ChatBubbleOutline,
                    title = "جاري تحميل المحادثة",
                    message = "يرجى الانتظار لحظة."
                )
            }
            return
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SofraOliveSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "خلي التواصل جوه سفرة للحفاظ على سلامة الطلب وحقوق الجميع.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SofraOlive,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (messages.isEmpty()) {
                item {
                    SofraEmptyState(
                        icon = Icons.Default.ChatBubbleOutline,
                        title = "ابدأ المحادثة",
                        message = "تقدر تتواصل هنا مباشرة مع المطبخ أو المندوب بخصوص طلب #${order.orderNumber}."
                    )
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    val isMine = msg.senderId == currentUserId
                    val roleLabel = UserRole.fromKey(msg.senderRole).labelAr
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            modifier = Modifier.widthIn(max = 280.dp),
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (isMine) 18.dp else 4.dp,
                                bottomEnd = if (isMine) 4.dp else 18.dp
                            ),
                            color = if (isMine) SofraOlive else SofraCard,
                            border = if (isMine) null else BorderStroke(1.dp, SofraSandDark)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                if (!isMine) {
                                    Text(
                                        text = "${msg.senderName} • $roleLabel",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SofraTerracotta,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(2.dp))
                                }
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isMine) Color.White else SofraInk
                                )
                            }
                        }
                    }
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickReplies) { quick ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SofraSand,
                    border = BorderStroke(1.dp, SofraSandDark),
                    onClick = { onSendMessage(order, quick) }
                ) {
                    Text(
                        text = quick,
                        style = MaterialTheme.typography.labelMedium,
                        color = SofraInk,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SofraCard)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = messageText,
                onValueChange = { messageText = it },
                placeholder = { Text("اكتب رسالتك...") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SofraCream,
                    unfocusedContainerColor = SofraCream,
                    focusedBorderColor = SofraTerracotta,
                    unfocusedBorderColor = SofraSandDark
                ),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = SofraTerracotta,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("send_chat_button"),
                onClick = {
                    val clean = messageText.trim()
                    if (clean.isNotEmpty()) {
                        onSendMessage(order, clean)
                        messageText = ""
                    }
                }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "إرسال", tint = Color.White)
                }
            }
        }
    }
}
