<template>
  <div class="search">
    <div>
      <el-card style="height: 60px">
        <div class="order-toolbar">
          <el-button v-if="showDelivery && allowOperation.editConsignee" @click="editAddress">
            修改收货地址
          </el-button>
          <el-button
            v-if="showDelivery && (allowOperation.showLogistics || orderPackages.length > 0)"
            @click="checkLogistics"
          >
            查看物流
          </el-button>
          <el-button v-if="canOrderTake" type="primary" @click="orderTake">
            {{ isAppointmentOrder ? "预约核销" : "订单核销" }}
          </el-button>
          <el-button v-if="showDelivery && canShip" type="primary" @click="openFulfill()">
            发货
          </el-button>
          <el-button
            v-if="showDelivery && allowOperation.showLogistics && logisticsType === 'SHUNFENG'"
            type="primary"
            plain
            @click="sfPrint"
          >
            下载面单
          </el-button>
          <el-button
            v-if="showDelivery && canShip && logisticsType !== 'SHUNFENG'"
            type="primary"
            plain
            @click="toPrint"
          >
            打印电子面单
          </el-button>
          <div class="toolbar-right">
            <el-button @click="orderLog">订单日志</el-button>
            <el-button @click="modifyRemark">添加备注</el-button>
            <el-button v-if="showDelivery" type="primary" plain @click="printOrder">
              打印发货单
            </el-button>
          </div>
        </div>
      </el-card>
      <el-card class="mt_10">
        <div class="order-info-grid">
          <div class="order-info-col">
            <div class="info-group-title">订单信息</div>
            <div class="div-item">
              <div class="div-item-left">订单号：</div>
              <div class="div-item-right">
                {{ orderInfo.order.sn }}
                <el-button link type="primary" size="small" @click="copySn">复制</el-button>
              </div>
            </div>
            <div class="div-item">
              <div class="div-item-left">订单来源：</div>
              <div class="div-item-right">
                {{ $filters.clientTypeWay(orderInfo.order.clientType) }}
              </div>
            </div>
            <div class="div-item">
              <div class="div-item-left">订单备注：</div>
              <div class="div-item-right">{{ orderInfo.order.sellerRemark || "暂无" }}</div>
            </div>

            <div class="div-item">
              <div class="div-item-left">订单状态：</div>
              <div class="div-item-right">
                {{ orderInfo.orderStatusValue }}
              </div>
            </div>

            <div class="div-item">
              <div class="div-item-left">下单时间：</div>
              <div class="div-item-right">
                {{ orderInfo.order.createTime }}
              </div>
            </div>
            <div
              class="div-item"
              v-if="orderInfo.order.verificationCode && !isAppointmentOrder && !isECouponOrder"
            >
              <div class="div-item-left">核验码：</div>
              <div class="div-item-right">{{ orderInfo.order.verificationCode }}</div>
            </div>
            <div class="div-item" v-if="isAppointmentOrder && appointmentVerification.totalCount">
              <div class="div-item-left">核销进度：</div>
              <div class="div-item-right">
                {{ appointmentVerification.verifiedCount || 0 }}/{{
                  appointmentVerification.totalCount
                }}
                <span
                  v-if="appointmentVerification.workOrderStatus"
                  style="margin-left: 8px; color: #909399"
                >
                  工单：{{ appointmentWorkOrderStatusText }}
                </span>
              </div>
            </div>
            <div class="div-item" v-if="isAppointmentOrder && appointmentSlotText">
              <div class="div-item-left">预约时段：</div>
              <div class="div-item-right">{{ appointmentSlotText }}</div>
            </div>
            <div class="div-item" v-for="(rows, gi) in appointmentFormGroups" :key="'form-' + gi">
              <div class="div-item-left">
                {{ appointmentFormGroups.length > 1 ? `补充信息${gi + 1}：` : "补充信息：" }}
              </div>
              <div class="div-item-right">
                <div v-for="row in rows" :key="row.fieldKey">
                  {{ row.fieldLabel }}：{{ row.value }}
                </div>
              </div>
            </div>
          </div>
          <div class="order-info-col" v-if="showInvoice">
            <div class="info-group-title">发票信息</div>
            <div class="div-item" v-if="orderInfo.order.needReceipt == false">
              <div class="div-item-left">发票信息：</div>
              <div class="div-item-right">暂无发票信息</div>
            </div>

            <div class="div-item" v-if="orderInfo.order.needReceipt == true">
              <div class="div-item-left">发票抬头：</div>
              <div class="div-item-right">
                {{
                  orderInfo.receipt && orderInfo.receipt.receiptTitle
                    ? orderInfo.receipt.receiptTitle
                    : "暂无"
                }}
              </div>
            </div>

            <div
              class="div-item"
              v-if="
                orderInfo.order.needReceipt == true &&
                orderInfo.receipt &&
                orderInfo.receipt.taxpayerId
              "
            >
              <div class="div-item-left">发票税号：</div>
              <div class="div-item-right">
                {{
                  orderInfo.receipt && orderInfo.receipt.taxpayerId
                    ? orderInfo.receipt.taxpayerId
                    : "暂无"
                }}
              </div>
            </div>

            <div class="div-item" v-if="orderInfo.order.needReceipt == true">
              <div class="div-item-left">发票内容：</div>
              <div class="div-item-right">
                {{
                  orderInfo.receipt && orderInfo.receipt.receiptContent
                    ? orderInfo.receipt.receiptContent
                    : "暂无"
                }}
              </div>
            </div>

            <div class="div-item" v-if="orderInfo.order.needReceipt == true">
              <div class="div-item-left">发票金额：</div>
              <div class="div-item-right">
                <priceColorScheme
                  v-if="orderInfo.receipt && orderInfo.receipt.receiptPrice"
                  :value="orderInfo.receipt.receiptPrice"
                  :color="mainColor"
                ></priceColorScheme>
                <span v-else>暂无</span>
              </div>
            </div>

            <div class="div-item" v-if="orderInfo.order.needReceipt == true">
              <div class="div-item-left">是否开票：</div>
              <div class="div-item-right">
                {{
                  orderInfo.receipt
                    ? orderInfo.receipt.receiptStatus === 0
                      ? "未开"
                      : "已开"
                    : "空"
                }}
              </div>
            </div>
          </div>
          <div class="order-info-col">
            <div class="info-group-title">收货与支付</div>
            <div
              class="div-item"
              v-if="showDelivery && orderInfo.order.deliveryMethod != 'SELF_PICK_UP'"
            >
              <div class="div-item-left">收货信息：</div>
              <div class="div-item-right">
                {{ orderInfo.order.consigneeName }}
                {{ orderInfo.order.consigneeMobile }}
                {{ orderInfo.order.consigneeAddressPath }}
                {{ orderInfo.order.consigneeDetail }}
              </div>
            </div>
            <div
              class="div-item"
              v-if="showDelivery && orderInfo.order.deliveryMethod == 'SELF_PICK_UP'"
            >
              <div class="div-item-left">自提信息：</div>
              <div class="div-item-right">
                {{ orderInfo.order.storeAddressPath }}
                {{ orderInfo.order.storeAddressMobile }}
              </div>
            </div>
            <div class="div-item">
              <div class="div-item-left">支付方式：</div>
              <div class="div-item-right">
                {{ orderInfo.paymentMethodValue }}
              </div>
            </div>

            <div class="div-item">
              <div class="div-item-left">买家留言：</div>
              <div class="div-item-right">{{ orderInfo.order.remark }}</div>
            </div>

            <div class="div-item" v-if="showDelivery">
              <div class="div-item-left">配送方式：</div>
              <div class="div-item-right">
                {{ orderInfo.deliveryMethodValue }}
              </div>
            </div>
          </div>
        </div>
      </el-card>
      <el-card v-if="showDelivery && orderPackages.length" class="mt_10 delivery-record-card">
        <div class="delivery-section-header">
          <div class="delivery-section-title-wrap">
            <span class="delivery-title-bar"></span>
            <span class="delivery-section-title">发货记录</span>
            <el-tag size="small" type="primary" effect="plain" round class="delivery-count-badge">
              共 {{ orderPackages.length }} 个包裹
            </el-tag>
          </div>
        </div>

        <div class="delivery-package-list">
          <div
            v-for="(pkg, pkgIdx) in orderPackages"
            :key="pkg.packageNo || pkg.id || pkgIdx"
            class="delivery-package-item"
          >
            <!-- 包裹顶部信息栏 -->
            <div class="pkg-bar">
              <div class="pkg-bar-left">
                <div class="pkg-index-tag">
                  <el-icon class="pkg-icon"><Box /></el-icon>
                  <span>包裹 {{ orderPackages.length > 1 ? `#${pkgIdx + 1}` : "" }}</span>
                </div>

                <el-tag
                  size="small"
                  :type="getFulfillmentTagType(pkg.fulfillmentMode)"
                  effect="light"
                  class="pkg-mode-tag"
                >
                  {{ getFulfillmentModeLabel(pkg.fulfillmentMode) }}
                </el-tag>

                <div v-if="!isNoDeliveryPackage(pkg)" class="pkg-express-group">
                  <span class="express-name">{{ pkg.logisticsName || "快递物流" }}</span>
                  <span class="express-divider">/</span>
                  <span class="express-no-label">运单号：</span>
                  <span class="express-no">{{ pkg.logisticsNo || "-" }}</span>
                  <el-tooltip content="复制运单号" placement="top" v-if="pkg.logisticsNo">
                    <span class="copy-icon-btn" @click="copyText(pkg.logisticsNo, '运单号')">
                      <el-icon><DocumentCopy /></el-icon>
                    </span>
                  </el-tooltip>
                </div>

                <div v-else class="pkg-no-express-group">
                  <span class="no-express-text">无需物流配送</span>
                  <span v-if="pkg.deliveryRemark" class="no-express-remark">
                    （备注：{{ pkg.deliveryRemark }}）
                  </span>
                </div>
              </div>

              <div class="pkg-bar-right">
                <div v-if="pkg.logisticsTime" class="pkg-time">
                  <el-icon class="clock-icon" style="margin-right: 4px"><Clock /></el-icon>
                  <span>发货时间：{{ pkg.logisticsTime }}</span>
                </div>
                <el-button
                  v-if="!isNoDeliveryPackage(pkg) && pkg.logisticsNo"
                  type="primary"
                  link
                  size="small"
                  class="pkg-track-btn"
                  @click="checkLogistics"
                >
                  <el-icon style="margin-right: 3px"><Van /></el-icon>
                  查看物流
                </el-button>
              </div>
            </div>

            <!-- 包裹内商品明细 -->
            <div class="pkg-goods-container">
              <div
                v-for="(item, itemIdx) in pkg.orderPackageItemList || []"
                :key="item.orderItemSn || item.id || itemIdx"
                class="pkg-goods-row"
              >
                <!-- 商品缩略图 -->
                <div class="pkg-goods-img-box">
                  <img :src="getPackageItemThumb(item)" class="pkg-goods-img" alt="商品图片" />
                </div>

                <!-- 商品详情 -->
                <div class="pkg-goods-detail">
                  <div class="pkg-goods-title" :title="item.goodsName">
                    {{ item.goodsName }}
                  </div>
                  <div v-if="getPackageItemSpecsText(item)" class="pkg-goods-specs">
                    {{ getPackageItemSpecsText(item) }}
                  </div>
                </div>

                <!-- 发货数量 -->
                <div class="pkg-goods-num-col">
                  <span class="pkg-num-label">发货数量</span>
                  <span class="pkg-num-val">× {{ item.deliverNumber || 1 }}</span>
                </div>
              </div>
            </div>

            <!-- 物流信息与动态跟踪栏 -->
            <div class="pkg-logistics-footer">
              <template v-if="!isNoDeliveryPackage(pkg)">
                <!-- 若已有物流轨迹节点 -->
                <div v-if="hasPackageTraces(pkg)" class="pkg-trace-content">
                  <el-tag size="small" type="success" effect="light" class="trace-status-tag">
                    最新轨迹
                  </el-tag>
                  <span class="trace-time">
                    {{ getLatestTrace(pkg)?.AcceptTime || getLatestTrace(pkg)?.acceptTime }}
                  </span>
                  <span
                    class="trace-desc"
                    :title="getLatestTrace(pkg)?.AcceptStation || getLatestTrace(pkg)?.remark"
                  >
                    {{ getLatestTrace(pkg)?.AcceptStation || getLatestTrace(pkg)?.remark }}
                  </span>
                  <el-button
                    type="primary"
                    link
                    size="small"
                    class="trace-more-btn"
                    @click="checkLogistics"
                  >
                    查看完整轨迹
                  </el-button>
                </div>

                <!-- 暂无第三方轨迹更新时 -->
                <div v-else class="pkg-trace-content">
                  <el-tag size="small" type="info" effect="light" class="trace-status-tag">
                    物流动态
                  </el-tag>
                  <span class="trace-desc">
                    已生成 {{ pkg.logisticsName || "快递" }} 运单（{{
                      pkg.logisticsNo
                    }}），等待快递网点揽收更新
                  </span>
                  <el-button
                    type="primary"
                    link
                    size="small"
                    class="trace-more-btn"
                    @click="checkLogistics"
                  >
                    查看物流
                  </el-button>
                </div>
              </template>

              <!-- 无需配送 -->
              <template v-else>
                <div class="pkg-trace-content">
                  <el-tag size="small" type="warning" effect="light" class="trace-status-tag">
                    配送说明
                  </el-tag>
                  <span class="trace-desc">
                    {{
                      pkg.deliveryRemark
                        ? `配送说明：${pkg.deliveryRemark}`
                        : "无需物流配送，商家已完成线上/线下交付"
                    }}
                  </span>
                </div>
              </template>
            </div>
          </div>
        </div>
      </el-card>
      <el-card class="mt_10 order-goods-card">
        <div v-loading="loading" class="order-fit-wrap">
          <table class="order-fit-table">
            <colgroup>
              <col style="width: 40%" />
              <col style="width: 18%" />
              <col style="width: 12%" />
              <col style="width: 8%" />
              <col style="width: 12%" />
              <col style="width: 10%" />
            </colgroup>
            <thead>
              <tr>
                <th>商品</th>
                <th>优惠</th>
                <th>单价</th>
                <th>数量</th>
                <th>退款数量</th>
                <th>小计</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in data" :key="row.sn || row.id">
                <td>
                  <div class="order-goods-cell">
                    <img alt="商品图片" :src="row.image" class="order-goods-img" />
                    <div class="order-goods-meta">
                      <div class="div-zoom">
                        <el-tag
                          v-if="isGiftItem(row)"
                          size="small"
                          type="danger"
                          effect="plain"
                          style="margin-right: 5px"
                        >
                          赠品
                        </el-tag>
                        <a class="link-text" @click="linkTo(row.goodsId ?? '', row.skuId ?? '')">
                          {{ row.goodsName }}
                        </a>
                      </div>
                      <span v-for="(item, key) in parseOrderItemSpecs(row.specs)" :key="key">
                        <span v-show="key != 'images'" class="order-goods-spec">
                          {{ key }} : {{ item }}
                        </span>
                      </span>
                      <el-popover trigger="hover" title="扫码在手机中查看" width="180">
                        <template #reference>
                          <img
                            src="../../../assets/qrcode.svg"
                            class="hover-pointer"
                            width="20"
                            height="20"
                            alt=""
                          />
                        </template>
                        <vue-qr
                          :text="wapLinkTo(row.goodsId ?? '', row.skuId ?? '')"
                          :margin="0"
                          colorDark="#000"
                          colorLight="#fff"
                          :size="150"
                        />
                      </el-popover>
                    </div>
                  </div>
                </td>
                <td>{{ getPromotionText(row) }}</td>
                <td>{{ $filters.unitPrice(row.unitPrice || 0, "￥") }}</td>
                <td>{{ row.num }}</td>
                <td>{{ row.returnGoodsNumber }}</td>
                <td>{{ $filters.unitPrice(row.flowPrice, "￥") }}</td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- 卡密信息（当前订单 orderItems；满赠赠品卡密在赠品子单详情查看） -->
        <div v-if="hasCardKeySection" class="ecoupon-card-keys mt_10">
          <h4>卡密信息</h4>
          <div v-for="line in cardKeyFulfillLines" :key="line.key" class="ecoupon-fulfill-block">
            <el-alert
              v-if="line.status !== 'DELIVERED'"
              :type="cardKeyFulfillAlertType(line.status)"
              show-icon
              :closable="false"
              :title="resolveCardKeyFulfillMessage(line)"
              class="mb_10"
            />
            <div v-else-if="line.cardKeys.length" class="order-fit-wrap mb_10">
              <table class="order-fit-table">
                <colgroup>
                  <col style="width: 8%" />
                  <col style="width: 16%" />
                  <col style="width: 36%" />
                  <col style="width: 20%" />
                  <col style="width: 10%" />
                  <col style="width: 10%" />
                </colgroup>
                <thead>
                  <tr>
                    <th>序号</th>
                    <th>卡号</th>
                    <th>卡密</th>
                    <th>发卡时间</th>
                    <th>状态</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr
                    v-for="(row, index) in lineCardKeyRows(line)"
                    :key="String(row.id ?? row.cardNo ?? index)"
                  >
                    <td>{{ index + 1 }}</td>
                    <td>{{ row.cardNo }}</td>
                    <td class="card-secret-cell">{{ row.cardSecret }}</td>
                    <td>{{ row.allocatedTime }}</td>
                    <td>{{ formatCardKeyStatus(String(row.status || "ALLOCATED")) }}</td>
                    <td>
                      <el-button
                        link
                        type="primary"
                        class="card-key-copy"
                        @click="copyCardKey(row)"
                      >
                        复制
                      </el-button>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <div class="goods-total">
          <ul>
            <li>
              <span class="label">商品总额：</span>
              <span class="txt">
                {{ $filters.unitPrice(orderInfo.order.priceDetailDTO.goodsPrice, "￥") }}
              </span>
            </li>
            <li
              v-if="
                orderInfo.order.priceDetailDTO.discountPrice &&
                Number(orderInfo.order.priceDetailDTO.discountPrice) > 0
              "
            >
              <span class="label">优惠金额：</span>
              <span class="txt" style="color: #f56c6c">
                -¥{{ $filters.unitPrice(orderInfo.order.priceDetailDTO.discountPrice) }}
              </span>
            </li>

            <li
              v-if="
                orderInfo.order.priceDetailDTO.couponPrice &&
                Number(orderInfo.order.priceDetailDTO.couponPrice) > 0
              "
            >
              <span class="label">优惠券金额：</span>
              <span class="txt" style="color: #f56c6c">
                -¥{{ $filters.unitPrice(orderInfo.order.priceDetailDTO.couponPrice) }}
              </span>
            </li>
            <li v-for="(item, index) in typeList" :key="index" class="discount-detail-row">
              <span class="label">{{ item.promotionName }}：</span>
              <span class="txt">-¥{{ $filters.unitPrice(item.discountPrice) }}</span>
            </li>
            <li v-if="showDelivery">
              <span class="label">运费：</span>
              <span class="txt">{{ $filters.unitPrice(orderInfo.order.freightPrice, "￥") }}</span>
            </li>
            <li v-if="orderInfo.order.priceDetailDTO.updatePrice">
              <span class="label">修改金额：</span>
              <span class="txt theme_color">
                ¥{{ $filters.unitPrice(orderInfo.order.priceDetailDTO.updatePrice) }}
              </span>
            </li>
            <li v-if="Number(orderInfo.order.priceDetailDTO.payPoint ?? 0) !== 0">
              <span class="label">使用积分：</span>
              <span class="txt flowPrice">{{ orderInfo.order.priceDetailDTO.payPoint }}</span>
            </li>
            <li class="total-row">
              <span class="label">应付金额：</span>
              <span class="txt flowPrice">
                ¥{{ $filters.unitPrice(orderInfo.order.flowPrice) }}
              </span>
            </li>
          </ul>
        </div>
      </el-card>
    </div>

    <el-dialog v-model="sellerRemarkModal" title="编辑备注" width="530px">
      <el-form ref="modifyRemarkFormRef" :model="modifyRemarkForm" label-width="100px">
        <el-form-item label="订单备注" prop="sellerRemark">
          <el-input v-model="modifyRemarkForm.sellerRemark" maxlength="20" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sellerRemarkModal = false">关闭</el-button>
        <el-button type="primary" @click="modifyRemarkSubmit">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="addressModal" title="修改收件信息" width="530px">
      <el-form ref="addressFormRef" :model="addressForm" label-width="100px" :rules="addressRule">
        <el-form-item label="收件人" prop="consigneeName">
          <el-input v-model="addressForm.consigneeName" maxlength="20" />
        </el-form-item>
        <el-form-item label="联系方式" prop="consigneeMobile">
          <el-input v-model="addressForm.consigneeMobile" maxlength="11" />
        </el-form-item>
        <el-form-item label="地址信息" prop="consigneeAddressPath">
          <span>{{ addressForm.consigneeAddressPath || addr }}</span>
          <el-button size="small" style="margin-left: 8px" @click="map?.open()">修改</el-button>
        </el-form-item>
        <el-form-item label="详细地址" prop="consigneeDetail">
          <el-input v-model="addressForm.consigneeDetail" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addressModal = false">关闭</el-button>
        <el-button type="primary" @click="editAddressSubmit">修改</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="orderLogModal" title="订单日志" width="60%">
      <div class="order-log-div">
        <el-table v-loading="loading" border :data="orderInfo.orderLogs || []" style="width: 100%">
          <el-table-column prop="operatorName" label="操作者" min-width="120" />
          <el-table-column prop="operatorType" label="操作类型" min-width="100" />
          <el-table-column prop="createTime" label="时间" width="180" />
          <el-table-column prop="message" label="日志" min-width="200" show-overflow-tooltip />
        </el-table>
      </div>
      <template #footer>
        <el-button @click="handelCancel">取消</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="fulfillModal" title="订单发货" width="1200px" append-to-body>
      <div v-if="showFulfillModeSelector" class="fulfill-mode-selector">
        <el-radio-group
          :model-value="fulfillForm.fulfillmentMode"
          @update:model-value="
            (v) => (fulfillForm.fulfillmentMode = v as typeof fulfillForm.fulfillmentMode)
          "
        >
          <el-radio v-if="allowOperation.fulfillWhole" label="WHOLE">整单发货</el-radio>
          <el-radio v-if="allowOperation.fulfillSplit" label="SPLIT">拆单发货</el-radio>
          <el-radio v-if="allowOperation.fulfillNoDelivery" label="NO_DELIVERY">无需配送</el-radio>
        </el-radio-group>
      </div>
      <div v-else-if="shouldShowSplitItems(fulfillForm.fulfillmentMode)" class="fulfill-mode-tip">
        继续拆单发货
      </div>

      <el-form ref="fulfillFormRef" :model="fulfillForm" label-width="100px" :rules="fulfillRules">
        <template v-if="shouldShowFulfillLogistics(fulfillForm.fulfillmentMode)">
          <el-form-item label="物流公司" prop="logisticsId">
            <el-select
              v-model="fulfillForm.logisticsId"
              placeholder="请选择物流公司"
              filterable
              style="width: 260px"
            >
              <el-option
                v-for="item in checkedLogistics"
                :key="getLogisticsId(item)"
                :label="getLogisticsName(item)"
                :value="getLogisticsId(item)"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="物流单号" prop="logisticsNo">
            <el-input
              v-model="fulfillForm.logisticsNo"
              placeholder="请输入物流单号"
              style="width: 260px"
            />
          </el-form-item>
        </template>

        <el-form-item
          v-if="shouldShowFulfillRemark(fulfillForm.fulfillmentMode)"
          label="配送说明"
          prop="deliveryRemark"
        >
          <el-input
            v-model="fulfillForm.deliveryRemark"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            placeholder="选填，如：商家自行配送，预计今日送达"
            style="width: 480px"
          />
        </el-form-item>

        <el-form-item label-width="0" class="part-delivery-goods-item">
          <div v-if="deliverableOrderItems.length" class="part-delivery-table-wrap">
            <el-table
              v-if="shouldShowSplitItems(fulfillForm.fulfillmentMode)"
              ref="fulfillTable"
              border
              :data="deliverableOrderItems"
              style="width: 100%"
              @selection-change="handleFulfillSelectionChange"
            >
              <el-table-column
                type="selection"
                width="55"
                :selectable="isPartDeliveryRowSelectable"
              />
              <el-table-column label="商品" min-width="420">
                <template #default="{ row }">
                  <div class="part-delivery-goods">
                    <img :src="row.image" class="part-delivery-goods-img" alt="" />
                    <div class="part-delivery-goods-info">
                      <div class="part-delivery-goods-name">
                        <el-tag
                          v-if="isGiftItem(row)"
                          size="small"
                          type="danger"
                          effect="plain"
                          style="margin-right: 5px"
                        >
                          赠品
                        </el-tag>
                        {{ row.goodsName }}
                      </div>
                      <div
                        v-for="(specValue, specKey) in parseOrderItemSpecs(row.specs)"
                        :key="specKey"
                        class="part-delivery-goods-spec"
                      >
                        <span v-if="specKey !== 'images'">{{ specKey }}：{{ specValue }}</span>
                      </div>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="单价" min-width="110" align="center">
                <template #default="{ row }">
                  {{ $filters.unitPrice(row.unitPrice || 0, "￥") }}
                </template>
              </el-table-column>
              <el-table-column label="待发/购买" min-width="120" align="center">
                <template #default="{ row }">
                  {{ getRemainingDeliveryNum(row) }} / {{ row.num }}
                </template>
              </el-table-column>
              <el-table-column label="本次发货" min-width="140" align="center">
                <template #default="{ row }">
                  <el-input-number
                    v-model="fulfillForm.deliveryNumMap[String(getOrderItemId(row) ?? '')]"
                    :min="1"
                    :max="getRemainingDeliveryNum(row)"
                    :precision="0"
                    controls-position="right"
                    size="default"
                    class="part-delivery-num-input"
                    @change="(val) => handleFulfillNumChange(row, val)"
                  />
                </template>
              </el-table-column>
              <el-table-column label="已发" min-width="80" align="center">
                <template #default="{ row }">
                  {{ getShippedPackageNum(row) }}
                </template>
              </el-table-column>
            </el-table>

            <el-table v-else border :data="deliverableOrderItems" style="width: 100%">
              <el-table-column label="商品" min-width="420">
                <template #default="{ row }">
                  <div class="part-delivery-goods">
                    <img :src="row.image" class="part-delivery-goods-img" alt="" />
                    <div class="part-delivery-goods-info">
                      <div class="part-delivery-goods-name">
                        <el-tag
                          v-if="isGiftItem(row)"
                          size="small"
                          type="danger"
                          effect="plain"
                          style="margin-right: 5px"
                        >
                          赠品
                        </el-tag>
                        {{ row.goodsName }}
                      </div>
                      <div
                        v-for="(specValue, specKey) in parseOrderItemSpecs(row.specs)"
                        :key="specKey"
                        class="part-delivery-goods-spec"
                      >
                        <span v-if="specKey !== 'images'">{{ specKey }}：{{ specValue }}</span>
                      </div>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="单价" min-width="110" align="center">
                <template #default="{ row }">
                  {{ $filters.unitPrice(row.unitPrice || 0, "￥") }}
                </template>
              </el-table-column>
              <el-table-column label="待发数量" min-width="120" align="center">
                <template #default="{ row }">
                  {{ getRemainingDeliveryNum(row) }}
                </template>
              </el-table-column>
              <el-table-column label="购买数量" min-width="100" align="center" prop="num" />
            </el-table>
          </div>
          <div v-else class="delivery-empty">暂无可发货商品</div>
        </el-form-item>
      </el-form>

      <div v-if="orderPackages.length" class="package-list">
        <div class="package-title">已有包裹</div>
        <el-table :data="orderPackages" border size="small">
          <el-table-column label="方式" width="100">
            <template #default="{ row }">
              {{ getFulfillmentModeLabel(row.fulfillmentMode) }}
            </template>
          </el-table-column>
          <el-table-column label="物流/说明" min-width="200">
            <template #default="{ row }">
              <template v-if="isNoDeliveryPackage(row)">
                无需配送
                <span v-if="row.deliveryRemark">（{{ row.deliveryRemark }}）</span>
              </template>
              <template v-else>{{ row.logisticsName }} / {{ row.logisticsNo }}</template>
            </template>
          </el-table-column>
          <el-table-column prop="logisticsTime" label="发货时间" width="170" />
        </el-table>
      </div>
      <template #footer>
        <el-button @click="fulfillModal = false">关闭</el-button>
        <el-button type="primary" :loading="fulfillSubmitting" @click="submitFulfill">
          确认发货
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="printModal" width="530px" @close="printCancel">
      <template #header>
        <div style="line-height: 26px; height: 26px">
          <span style="float: left">打印发货单</span>
          <el-button
            size="small"
            style="margin-right: 35px; float: right; padding-bottom: 2px"
            @click="printHiddenInfo"
          >
            {{ printHiddenFlag ? "显示" : "隐藏" }}敏感信息
          </el-button>
        </div>
      </template>
      <div style="max-height: 500px; overflow-y: auto; overflow-x: hidden">
        <div id="printInfo">
          <el-row v-if="orderInfo.order.remark !== ''">
            <el-col :span="24">
              <p class="lineH30 f14">备注：{{ orderInfo.order.remark }}</p>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12">
              <p class="lineH30 f14">收件人：{{ orderInfo.order.consigneeName }}</p>
            </el-col>
            <el-col v-if="orderInfo.order.consigneeMobile" :span="12">
              <p v-if="printHiddenFlag" class="lineH30 f14">
                手机号：{{
                  orderInfo.order.consigneeMobile.replace(/^(.{3})(?:\d+)(.{4})$/, "$1****$2")
                }}
              </p>
              <p v-else class="lineH30 f14">手机号：{{ orderInfo.order.consigneeMobile }}</p>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="24">
              <p class="lineH30 f14">
                收货地址：{{ orderInfo.order.consigneeAddressPath
                }}{{ orderInfo.order.consigneeDetail }}
              </p>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="24">
              <p class="printgoodtitle">商品信息</p>
              <div class="printgoodinfo">
                <div
                  v-for="(item, index) in orderInfo.orderItems"
                  :key="index"
                  class="printgooditem"
                >
                  <div class="printgoodname">
                    <p>{{ item.goodsName }}</p>
                    <div class="printgoodguid">
                      <span
                        v-for="(itemchild, keychild) in parseOrderItemSpecs(item.specs)"
                        :key="keychild"
                      >
                        <span class="printgoodguiditem" v-if="keychild != 'images'">
                          {{ keychild }} : {{ itemchild }}
                        </span>
                      </span>
                    </div>
                  </div>
                  <span class="printgoodnumber">数量：{{ item.num }}</span>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </div>

      <template #footer>
        <el-button @click="printModal = false">关闭</el-button>
        <el-button type="primary" @click="handlePrintInvoice">打印发货单</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="logisticsModal" title="查询物流" width="40%">
      <div class="layui-layer-wrap">
        <dl>
          <dt>订单号：</dt>
          <dd>
            <div class="text-box">{{ sn }}</div>
          </dd>
        </dl>
      </div>
      <template v-if="packageTraceList.length > 0">
        <div v-for="(packageItem, packageIndex) in packageTraceList" :key="packageIndex">
          <div class="layui-layer-wrap">
            <template v-if="isNoDeliveryPackage(packageItem)">
              <dl>
                <dt>配送方式：</dt>
                <dd><div class="text-box">无需配送</div></dd>
              </dl>
              <dl v-if="packageItem.logisticsTime">
                <dt>发货时间：</dt>
                <dd>
                  <div class="text-box">{{ packageItem.logisticsTime }}</div>
                </dd>
              </dl>
              <dl v-if="packageItem.deliveryRemark">
                <dt>配送说明：</dt>
                <dd>
                  <div class="text-box">{{ packageItem.deliveryRemark }}</div>
                </dd>
              </dl>
            </template>
            <template v-else>
              <dl>
                <dt>物流公司：</dt>
                <dd>
                  <div class="text-box">{{ packageItem.logisticsName }}</div>
                </dd>
              </dl>
              <dl>
                <dt>快递单号：</dt>
                <dd>
                  <div class="text-box">{{ packageItem.logisticsNo }}</div>
                </dd>
              </dl>
            </template>
            <div class="div-express-log">
              <ul class="express-log express-log-name">
                <li v-for="(item, index) in packageItem.orderPackageItemList" :key="index">
                  <span class="time" style="width: 50%">
                    <span>商品名称：</span>
                    <span>{{ item.goodsName }}</span>
                  </span>
                  <span class="time" style="width: 30%">
                    <span>发货时间：</span>
                    <span>{{ item.logisticsTime }}</span>
                  </span>
                  <span class="time" style="width: 20%">
                    <span>发货数量：</span>
                    <span>{{ item.deliverNumber }}</span>
                  </span>
                </li>
              </ul>
            </div>
            <div v-if="!isNoDeliveryPackage(packageItem)" class="div-express-log">
              <ul v-if="packageItem.traces?.traces?.length" class="express-log">
                <li v-for="(item, index) in packageItem.traces?.traces || []" :key="index">
                  <span class="time">{{ item.AcceptTime || item.acceptTime }}</span>
                  <span class="detail">{{ item.AcceptStation || item.remark }}</span>
                </li>
              </ul>
              <ul v-else class="express-log">
                <li>暂无物流信息</li>
              </ul>
            </div>
          </div>
        </div>
      </template>
      <div v-if="packageTraceList.length == 0 && logisticsInfo">
        <div class="layui-layer-wrap">
          <dl>
            <dt>物流公司：</dt>
            <dd>
              <div class="text-box">{{ logisticsInfo.shipper }}</div>
            </dd>
          </dl>
          <dl>
            <dt>快递单号：</dt>
            <dd>
              <div class="text-box">{{ logisticsInfo.logisticCode }}</div>
            </dd>
          </dl>
          <div class="div-express-log">
            <ul v-if="logisticsInfo?.traces?.length" class="express-log">
              <li v-for="(item, index) in logisticsInfo.traces || []" :key="index">
                <span class="time">{{ item.AcceptTime }}</span>
                <span class="detail">{{ item.AcceptStation }}</span>
              </li>
            </ul>
            <ul v-else class="express-log">
              <li>暂无物流信息</li>
            </ul>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="logisticsModal = false">取消</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="faceSheetModal" title="打印电子面单" width="500px">
      <el-form
        ref="faceSheetFormRef"
        :model="faceSheetForm"
        :rules="faceSheetFormValidate"
        label-width="90px"
      >
        <el-form-item label="物流公司" prop="logisticsId">
          <el-select v-model="faceSheetForm.logisticsId" placeholder="请选择" style="width: 250px">
            <el-option
              v-for="(item, i) in checkedLogistics"
              :key="i"
              :label="item.name ?? ''"
              :value="item.logisticsId ?? ''"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="faceSheetModal = false">关闭</el-button>
        <el-button type="primary" @click="submitFaceSheet">打印</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="orderTakeModal"
      :title="isAppointmentOrder ? '预约核销' : '订单核销'"
      width="560px"
    >
      <template v-if="isAppointmentOrder">
        <el-alert
          v-if="(appointmentVerification.verifiedCount || 0) > 0"
          type="info"
          :closable="false"
          show-icon
          class="mb_10"
        >
          已核销 {{ appointmentVerification.verifiedCount }}/{{
            appointmentVerification.totalCount
          }}， 请继续输入剩余核销码直至全部完成。
        </el-alert>
        <el-form
          ref="appointmentTakeFormRef"
          :model="appointmentTakeForm"
          label-width="100px"
          :rules="appointmentTakeValidate"
        >
          <el-form-item label="服务人员" prop="staffId">
            <el-select
              v-model="appointmentTakeForm.staffId"
              placeholder="请选择启用中的服务人员"
              style="width: 100%"
              filterable
            >
              <el-option
                v-for="item in enabledStaffList"
                :key="item.id ?? ''"
                :label="item.staffName ?? ''"
                :value="item.id ?? ''"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="核销码" prop="code">
            <el-input
              v-model="appointmentTakeForm.code"
              placeholder="请输入预约核销码"
              maxlength="16"
              clearable
              @keyup.enter="appointmentVerifySubmit"
            />
          </el-form-item>
        </el-form>
        <el-table
          v-if="appointmentVerification.codes && appointmentVerification.codes.length"
          :data="appointmentVerification.codes || []"
          border
          size="small"
          class="mt_10"
        >
          <el-table-column prop="seqNo" label="序号" width="70" />
          <el-table-column prop="code" label="核销码" min-width="120" />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              {{ row.status === "USED" ? "已核销" : "待核销" }}
            </template>
          </el-table-column>
        </el-table>
      </template>
      <el-form
        v-else
        ref="orderTakeFormRef"
        :model="orderTakeForm"
        label-width="100px"
        :rules="orderTakeValidate"
      >
        <el-form-item label="核销码" prop="qrCode">
          <el-input
            v-model="orderTakeForm.qrCode"
            placeholder="请输入核销码"
            maxlength="10"
            clearable
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="orderTakeModal = false">取消</el-button>
        <el-button
          type="primary"
          :loading="appointmentVerifyLoading"
          @click="isAppointmentOrder ? appointmentVerifySubmit() : orderTakeSubmit()"
        >
          核销
        </el-button>
      </template>
    </el-dialog>

    <multipleMap ref="map" @callback="selectedRegion" />
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref, watch } from "vue";
import { onBeforeRouteLeave, useRoute, useRouter } from "vue-router";
import { Box, DocumentCopy, Clock, Van } from "@element-plus/icons-vue";
import * as API_Order from "@/api/order";
import * as API_Logistics from "@/api/logistics";
import { regexp as RegExp } from "@spring-breeze/shared";

import multipleMap from "@/views/my-components/map/multiple-map.vue";
import vueQr from "vue-qr";
import { printElement } from "@/utils/print";
import { formatCardKeyStatus } from "@/constants/card-key";
import {
  collectCardKeyFulfillLines,
  orderHasCardKeySection,
  cardKeyFulfillAlertType,
  resolveCardKeyFulfillMessage,
  type CardKeyFulfillLine,
} from "@/constants/goods-type";
import {
  validateFulfillForm,
  isNoDeliveryPackage,
  getFulfillmentModeLabel,
  resolveDefaultFulfillmentMode,
  canShowShipButton,
  buildFulfillPayload as buildFulfillPayloadFromForm,
  canShowFulfillModeSelector,
  shouldShowFulfillLogistics,
  shouldShowFulfillRemark,
  shouldShowSplitItems,
  needsFulfillFormValidate,
  getFulfillmentTagType as resolveFulfillmentTagType,
  getRemainingDeliveryNum as resolveRemainingDeliveryNum,
  filterDeliverableOrderItems,
  type FulfillmentMode,
} from "@/utils/order-fulfill";
import {
  getEnabledServiceStaff,
  getAppointmentVerificationByOrderSn,
  verifyAppointmentCode,
} from "@/api/appointment";
import { WORK_ORDER_STATUS_LABEL, parseFormAnswerGroups } from "@/constants/appointment";
import { Message } from "@/utils/message";

import config from "@/config";

const mainColor = config.mainColor;
defineOptions({ name: "orderDetail" });

const route = useRoute();

const router = useRouter();

/** 路由 query 统一成字符串 */
function queryValue(raw: unknown): string {
  return Array.isArray(raw) ? String(raw[0] ?? "") : String(raw ?? "");
}

// 模板 ref（与表单 data 同名的改为 xxxRef，避免互相覆盖）
/** Element Plus 表单实例（只声明页面用到的方法） */
interface FormInstanceLike {
  validate: (callback: (valid: boolean) => void) => void;
  validateField?: (props: string | string[]) => void;
  clearValidate?: () => void;
  resetFields?: () => void;
}

/** el-table 实例（部分发货勾选用） */
interface TableInstanceLike {
  clearSelection?: () => void;
  toggleRowSelection?: (row: unknown, selected?: boolean) => void;
}

const modifyRemarkFormRef = ref<FormInstanceLike | null>(null);

const addressFormRef = ref<FormInstanceLike | null>(null);

const faceSheetFormRef = ref<FormInstanceLike | null>(null);

const appointmentTakeFormRef = ref<FormInstanceLike | null>(null);

const orderTakeFormRef = ref<FormInstanceLike | null>(null);

const fulfillFormRef = ref<FormInstanceLike | null>(null);

const fulfillTable = ref<TableInstanceLike | null>(null);

const map = ref<MultipleMapInstance | null>(null);

const typeList = ref<DiscountPriceItem[]>([]);

const printHiddenFlag = ref(false);

const loading = ref(false);

const logisticsType = ref("KUAIDINIAO");

const someJSONdata = ref("");

const faceSheetForm = reactive({
  logisticsId: "",
});

const faceSheetFormValidate = {
  logisticsId: [{ required: true, message: "请选择物流公司" }],
};

const logisticsModal = ref(false);

const faceSheetModal = ref(false);

const logisticsInfo = ref<PackageTraces>({
  shipper: "",
});

const packageTraceList = ref<OrderPackage[]>([]);

const sellerRemarkModal = ref(false);

const addr = ref("");

const regionId = ref("");

const orderLogModal = ref(false);

const checkedLogistics = ref<LogisticsOption[]>([]); //选中的物流公司集合
const allowOperation = ref<Record<string, boolean>>({}); //订单可才做选项
const sn = ref(""); //订单编号
/** 订单主表（详情接口返回，字段名与后端一致） */
interface OrderBase {
  id?: string | number;
  sn?: string;
  orderType?: string;
  orderStatus?: string;
  clientType?: string;
  createTime?: string;
  paymentTime?: string;
  paymentMethod?: string;
  paymentMethodValue?: string;
  deliveryMethod?: string;
  deliveryMethodValue?: string;
  orderStatusValue?: string;
  remark?: string;
  sellerRemark?: string;
  verificationCode?: string;
  needReceipt?: boolean | number;
  flowPrice?: number | string;
  freightPrice?: number | string;
  goodsPrice?: number | string;
  discountPrice?: number | string;
  consigneeName?: string;
  consigneeMobile?: string;
  consigneeAddressPath?: string;
  consigneeAddressIdPath?: string;
  consigneeDetail?: string;
  storeAddressPath?: string;
  storeAddressMobile?: string;
  priceDetailDTO: PriceDetail;
  [key: string]: unknown;
}

/** 订单行（商品） */
interface OrderItemLine {
  id?: string | number;
  sn?: string;
  orderItemId?: string | number;
  skuId?: string | number;
  goodsId?: string | number;
  goodsName?: string;
  image?: string;
  goodsImage?: string;
  spec?: string;
  specs?: string;
  simpleSpecs?: string;
  num?: number;
  unitPrice?: number | string;
  price?: number | string;
  goodsPrice?: number | string;
  flowPrice?: number | string;
  promotionType?: string;
  promotionId?: string;
  returnGoodsNumber?: number;
  deliverNumber?: number;
  remainDeliverNumber?: number;
  cardKeys?: Array<Record<string, unknown>>;
  [key: string]: unknown;
}

/** 订单操作记录 */
interface OrderLog {
  id?: string | number;
  message?: string;
  createTime?: string;
  operatorName?: string;
  operatorRole?: string;
  [key: string]: unknown;
}

/** 发票信息 */
interface OrderReceipt {
  receiptTitle?: string;
  receiptType?: string;
  receiptContent?: string;
  receiptTaxNo?: string;
  receiptEmail?: string;
  taxpayerId?: string;
  receiptPrice?: number | string;
  /** 0 未开 / 1 已开 */
  receiptStatus?: number;
  [key: string]: unknown;
}

/** 优惠明细行（后端 DiscountPriceItem，promotionName 是枚举描述） */
interface DiscountPriceItem {
  promotionTypeEnum?: string;
  promotionId?: string;
  promotionName?: string;
  discountPrice?: number;
  goodsId?: string;
  skuId?: string;
  [key: string]: unknown;
}

/** 价格明细（订单详情里的 priceDetailDTO） */
interface PriceDetail {
  goodsPrice?: number | string;
  couponPrice?: number | string;
  discountPrice?: number | string;
  payPoint?: number | string;
  updatePrice?: number | string;
  discountPriceDetail?: DiscountPriceItem[];
  [key: string]: unknown;
}

/** 包裹内商品行 */
interface OrderPackageItem {
  id?: string | number;
  sn?: string;
  orderItemSn?: string;
  orderItemId?: string | number;
  orderItemsId?: string | number;
  goodsName?: string;
  thumbnail?: string;
  spec?: string;
  specs?: string;
  num?: number;
  deliverNumber?: number;
  logisticsTime?: string;
  [key: string]: unknown;
}

/** 物流轨迹 */
interface LogisticsTrace {
  AcceptTime?: string;
  acceptTime?: string;
  AcceptStation?: string;
  acceptStation?: string;
  remark?: string;
  [key: string]: unknown;
}

/** 物流信息（后端 Traces：物流公司 + 运单号 + 轨迹节点） */
interface PackageTraces {
  shipper?: string;
  logisticCode?: string;
  traces?: LogisticsTrace[];
  [key: string]: unknown;
}

/** 包裹（一个订单可能拆多个包裹） */
interface OrderPackage {
  id?: string | number;
  packageNo?: string;
  orderSn?: string;
  orderItemSn?: string;
  deliveryNo?: string;
  orderPackageItemList?: OrderPackageItem[];
  traces?: PackageTraces;
  goodsName?: string;
  deliverNumber?: number;
  fulfillmentMode?: string;
  deliveryRemark?: string;
  logisticsRequired?: boolean;
  logisticsName?: string;
  logisticsCode?: string;
  logisticsNo?: string;
  logisticsTime?: string;
  [key: string]: unknown;
}

/** 物流公司（发货 / 电子面单下拉） */
interface LogisticsOption {
  id?: string | number;
  logisticsId?: string | number;
  logisticsName?: string;
  logisticsCompany?: string;
  name?: string;
  [key: string]: unknown;
}

/** 预约核销码 */
interface AppointmentVerifyCode {
  id?: string | number;
  code?: string;
  seqNo?: number;
  status?: string;
  staffId?: string;
  staffName?: string;
  verifiedTime?: string;
  [key: string]: unknown;
}

/** 预约核销进度（按订单号查询） */
interface AppointmentVerification {
  orderSn?: string;
  orderStatus?: string;
  serviceMode?: string;
  slotDate?: string;
  slotStartTime?: string;
  slotEndTime?: string;
  formAnswerJson?: string;
  workOrderVisible?: boolean;
  workOrderId?: string;
  workOrderSn?: string;
  workOrderStatus?: string;
  totalCount?: number;
  verifiedCount?: number;
  codes?: AppointmentVerifyCode[];
  [key: string]: unknown;
}

/** 预约核销结果（提交核销码后返回） */
interface AppointmentVerifyResult {
  orderSn?: string;
  code?: string;
  seqNo?: number;
  totalCount?: number;
  verifiedCount?: number;
  allVerified?: boolean;
  orderCompleted?: boolean;
  workOrderStatus?: string;
  workOrderVisible?: boolean;
  [key: string]: unknown;
}

/** 服务人员（预约核销下拉） */
interface ServiceStaffOption {
  id?: string | number;
  staffName?: string;
  [key: string]: unknown;
}

/** 地址选择器回调（级联选择 / 高德地图两种来源） */
interface RegionSelectNode {
  id?: string | number;
  name?: string;
  [key: string]: unknown;
}

interface RegionSelectPayload {
  type?: string;
  data?: RegionSelectNode[] | { addr?: string; addrId?: string; [key: string]: unknown };
}

/** multiple-map 组件实例（父组件只用到 open） */
interface MultipleMapInstance {
  open: () => void;
}

/** 反票 / 电子面单等单个字段集合 */
interface OrderInfo {
  order: OrderBase;
  orderItems?: OrderItemLine[];
  orderLogs?: OrderLog[];
  receipt?: OrderReceipt;
  orderStatusValue?: string;
  deliveryMethodValue?: string;
  paymentMethodValue?: string;
  allowOperationVO?: Record<string, boolean>;
  value?: unknown;
  [key: string]: unknown;
}

const orderInfo = ref<OrderInfo>({
  order: {
    priceDetailDTO: {},
  },
});

const modifyRemarkForm = reactive({
  sellerRemark: "",
});

const fulfillModal = ref(false);

const fulfillSubmitting = ref(false);

const autoOpenFulfill = ref(true);

const fulfillForm = ref({
  fulfillmentMode: "WHOLE" as FulfillmentMode,
  logisticsNo: "",
  logisticsId: "" as string | number,
  deliveryRemark: "",
  selectedOrderItemIds: [] as Array<string | number>,
  deliveryNumMap: {} as Record<string, number | undefined>,
});

const orderPackages = ref<OrderPackage[]>([]);

const addressModal = ref(false);

const printModal = ref(false);

const orderTakeModal = ref(false);

const orderTakeForm = reactive({
  qrCode: "",
});

const appointmentVerification = ref<AppointmentVerification>({
  codes: [],
  totalCount: 0,
  verifiedCount: 0,
  workOrderStatus: "",
  workOrderVisible: false,
});

const enabledStaffList = ref<ServiceStaffOption[]>([]);

const appointmentTakeForm = ref({
  staffId: "",
  code: "",
});

const appointmentVerifyLoading = ref(false);

const appointmentTakeValidate = {
  staffId: [{ required: true, message: "请选择服务人员", trigger: "change" }],
  code: [{ required: true, message: "核销码不能为空", trigger: "blur" }],
};

const orderTakeValidate = {
  qrCode: [{ required: true, message: "订单核销码不能为空", trigger: "blur" }],
};
//收件地址表单
const addressForm = reactive({
  consigneeName: "",
  consigneeMobile: "",
  consigneeDetail: "",
  consigneeAddressPath: "",
  consigneeAddressIdPath: "",
});

const fulfillRules = {
  logisticsNo: [{ required: true, message: "发货单号不能为空", trigger: "change" }],
  logisticsId: [{ required: true, message: "请选择物流公司", trigger: "change" }],
};

const addressRule = {
  consigneeName: [{ required: true, message: "收货人姓名不能为空", trigger: "blur" }],
  consigneeMobile: [
    { required: true, message: "联系方式不能为空", trigger: "blur" },
    {
      pattern: RegExp.mobile,
      trigger: "blur",
      message: "请输入正确的手机号",
    },
  ],
  consigneeDetail: [{ required: true, message: "详细地址不能为空", trigger: "blur" }],
};

const data = ref<OrderItemLine[]>([]); // 表单数据

/** 电子卡券订单：隐藏物流/发货/售后，展示 orderItems[].cardKeys（FR-S-04 / FR-S-05） */
const isECouponOrder = computed(() => {
  const t = orderInfo.value?.order?.orderType;
  return t === "E_COUPON" || route.query.orderType === "E_COUPON";
});

const isVirtualOrder = computed(() => {
  const t = orderInfo.value?.order?.orderType;
  return t === "VIRTUAL" || route.query.orderType === "VIRTUAL";
});

const isAppointmentOrder = computed(() => {
  const t = orderInfo.value?.order?.orderType;
  // 详情未回时用路由 query 兜底
  return t === "APPOINTMENT" || route.query.orderType === "APPOINTMENT";
});

const isNonPhysicalOrder = computed(() => {
  return isVirtualOrder.value || isECouponOrder.value || isAppointmentOrder.value;
});
/** 实物订单才展示收货、配送、运费和发货记录 */
const showDelivery = computed(() => {
  return !isNonPhysicalOrder.value;
});
/** 实物订单始终展示发票；卡密、预约、虚拟仅在买家索取发票时展示 */
const showInvoice = computed(() => {
  const order = orderInfo.value && orderInfo.value.order;
  if (!order) return false;
  if (order.needReceipt === true) return true;
  return showDelivery.value;
});

const appointmentWorkOrderStatusText = computed(() => {
  const status = appointmentVerification.value.workOrderStatus;
  return (status && WORK_ORDER_STATUS_LABEL[status]) || status || "—";
});

const appointmentSlotText = computed(() => {
  const v = appointmentVerification.value || {};
  if (!v.slotDate) return "";
  const date = String(v.slotDate).slice(0, 10);
  const slot = v.slotStartTime && v.slotEndTime ? `${v.slotStartTime}-${v.slotEndTime}` : "";
  return [date, slot].filter(Boolean).join(" ");
});

const appointmentFormGroups = computed(() => {
  return parseFormAnswerGroups(appointmentVerification.value?.formAnswerJson);
});

const hasCardKeySection = computed(() => {
  return orderHasCardKeySection({
    orderItems: data.value,
    isECouponOrder: isECouponOrder.value,
  });
});

const cardKeyFulfillLines = computed(() => {
  return collectCardKeyFulfillLines(data.value);
});

const canShip = computed(() => {
  return canShowShipButton(allowOperation.value, orderInfo.value?.order);
});

const showFulfillModeSelector = computed(() => {
  return canShowFulfillModeSelector(
    orderInfo.value?.order?.orderStatus,
    allowOperation.value || {},
  );
});

const deliverableOrderItems = computed(() => {
  return filterDeliverableOrderItems(data.value || [], getOrderItemId, getRemainingDeliveryNum);
});

const canOrderTake = computed(() => {
  if (isAppointmentOrder.value) {
    const order = orderInfo.value?.order;
    if (!order || order.orderStatus !== "TAKE") return false;
    return (
      (appointmentVerification.value.verifiedCount || 0) <
      (appointmentVerification.value.totalCount || 0)
    );
  }
  if (allowOperation.value.take) return true;
  const order = orderInfo.value?.order;
  if (!order) return false;
  const isVirtual = route.query.orderType === "VIRTUAL" || order.orderType === "VIRTUAL";
  return isVirtual && order.orderStatus === "TAKE";
});

watch(
  () => route.query,
  (to, _from) => {
    router.go(0);
  },
);

onMounted(() => {
  sn.value = queryValue(route.query.sn);
  getDataDetail();
  getLogisticsSetting();
  getOrderPackages();
});

onBeforeRouteLeave((to, _from, next) => {
  if (to.name === "order-list" || to.name === "virtualOrderList") {
    to.meta.keepAlive = true;
  }
  next();
});

function lineCardKeyRows(line: CardKeyFulfillLine): Array<Record<string, unknown>> {
  return line.cardKeys || [];
}

function copyText(text?: unknown, label = "内容"): void {
  if (!text) return;
  if (navigator.clipboard && navigator.clipboard.writeText) {
    navigator.clipboard
      .writeText(String(text))
      .then(() => {
        Message.success(`${label}已复制`);
      })
      .catch(() => {
        fallbackCopyText(String(text), label);
      });
  } else {
    fallbackCopyText(String(text), label);
  }
}

function fallbackCopyText(text: string, label = "内容"): void {
  const ta = document.createElement("textarea");
  ta.value = text;
  ta.style.position = "fixed";
  ta.style.opacity = "0";
  document.body.appendChild(ta);
  ta.select();
  document.execCommand("copy");
  document.body.removeChild(ta);
  Message.success(`${label}已复制`);
}

function copySn() {
  copyText(orderInfo.value?.order?.sn, "订单号");
}

function copyCardKey(row: Record<string, unknown>): void {
  const text = `卡号：${row.cardNo || ""}\n卡密：${row.cardSecret || ""}`;
  if (navigator.clipboard && navigator.clipboard.writeText) {
    navigator.clipboard.writeText(text).then(() => {
      Message.success("已复制到剪贴板");
    });
  } else {
    const ta = document.createElement("textarea");
    ta.value = text;
    document.body.appendChild(ta);
    ta.select();
    document.execCommand("copy");
    document.body.removeChild(ta);
    Message.success("已复制到剪贴板");
  }
}
/** 是否赠品：promotionType 是逗号分隔的促销类型串，"GROUP_BUY,GIFT" 这类组合促销也算赠品 */
function isGiftItem(row: Record<string, unknown>): boolean {
  if (!row) return false;
  return String(row.promotionType || "")
    .split(",")
    .includes("GIFT");
}

function getPromotionText(row: Record<string, unknown>): string {
  let resultText = "";
  if (row && row.promotionType) {
    // 后端 promotionType 是逗号分隔的促销类型串
    const type = String(row.promotionType).split(",");
    if (type.indexOf("GIFT") !== -1) resultText += "满赠赠品 ";
    if (type.indexOf("GROUP_BUY") !== -1) resultText += "拼团 ";
    if (type.indexOf("SECKILL") !== -1) resultText += "秒杀 ";
    if (type.indexOf("COUPON") !== -1) resultText += "优惠券 ";
    if (type.indexOf("FULL_DISCOUNT") !== -1) resultText += "满减 ";
    if (type.indexOf("POINTS_GOODS") !== -1) resultText += "积分商品 ";
  }
  return resultText === "" ? "未参与" : resultText;
}
/** 子订单 id：id → orderItemId → sn（后端三者都可能缺失，缺失返回 undefined） */
function getOrderItemId(item: Record<string, unknown>): string | number | undefined {
  if (!item) return undefined;
  const id = item.id ?? item.orderItemId ?? item.sn;
  if (id == null || id === "") return undefined;
  return typeof id === "string" || typeof id === "number" ? id : String(id);
}

function getLogisticsId(item: LogisticsOption): string | number {
  const id = item?.logisticsId ?? item?.id;
  if (id == null || id === "") return "";
  return typeof id === "string" || typeof id === "number" ? id : String(id);
}

function getLogisticsName(item: LogisticsOption): string {
  const name =
    item?.logisticsName ?? item?.name ?? item?.logisticsCompany ?? item?.logisticsId ?? item?.id;
  return name == null ? "" : String(name);
}
/** 解析商品规格 JSON（后端存的是 JSON 字符串） */
function parseOrderItemSpecs(specs?: unknown): Record<string, unknown> {
  if (!specs) return {};
  try {
    const parsed = typeof specs === "string" ? JSON.parse(specs) : specs;
    return parsed && typeof parsed === "object" ? (parsed as Record<string, unknown>) : {};
  } catch (e) {
    return {};
  }
}

function getShippedPackageNum(item: OrderItemLine): number {
  if (item != null && item.deliverNumber != null) {
    const direct = Number(item.deliverNumber);
    if (Number.isFinite(direct)) return direct;
  }
  const orderItemId = getOrderItemId(item);
  if (!orderItemId || !orderPackages.value.length) return 0;
  let total = 0;
  orderPackages.value.forEach((pkg) => {
    (pkg.orderPackageItemList || []).forEach((pkgItem) => {
      if (isPackageItemMatch(item, pkgItem)) {
        total += Number(pkgItem.deliverNumber ?? pkgItem.num ?? 0);
      }
    });
  });
  return total;
}

function isPackageItemMatch(
  orderItem: Record<string, unknown>,
  pkgItem: OrderPackageItem,
): boolean {
  const orderKeys = [
    getOrderItemId(orderItem),
    orderItem?.sn,
    orderItem?.id,
    orderItem?.orderItemId,
  ]
    .filter(Boolean)
    .map(String);
  const pkgKeys = [
    pkgItem.orderItemSn,
    pkgItem.orderItemId,
    pkgItem.orderItemsId,
    pkgItem.id,
    pkgItem.sn,
  ]
    .filter(Boolean)
    .map(String);
  return pkgKeys.some((key) => orderKeys.includes(key));
}

function getPackageItemThumb(item: OrderPackageItem): string {
  if (item && item.thumbnail) {
    return item.thumbnail;
  }
  const match = (data.value || []).find((row) => isPackageItemMatch(row, item));
  return match?.image || match?.goodsImage || "";
}

function getPackageItemSpecsText(item: OrderPackageItem): string {
  const match = (data.value || []).find((row) => isPackageItemMatch(row, item));
  if (!match || !match.specs) return "";
  try {
    const specsObj = parseOrderItemSpecs(match.specs);
    if (!specsObj || typeof specsObj !== "object") return "";
    return Object.entries(specsObj)
      .filter(([k]) => k !== "images")
      .map(([k, v]) => `${k}: ${v}`)
      .join("  |  ");
  } catch (e) {
    return "";
  }
}

function getFulfillmentTagType(
  mode?: string,
): "primary" | "success" | "warning" | "info" | "danger" {
  return resolveFulfillmentTagType(mode);
}

function hasPackageTraces(pkg: OrderPackage): boolean {
  const traces = pkg?.traces?.traces;
  return Array.isArray(traces) && traces.length > 0;
}
/** 最新一条物流轨迹（无轨迹返回 null） */
function getLatestTrace(pkg: OrderPackage): LogisticsTrace | null {
  if (!hasPackageTraces(pkg)) return null;
  return pkg.traces?.traces?.[0] ?? null;
}

function getRemainingDeliveryNum(item: Record<string, unknown>): number {
  return resolveRemainingDeliveryNum(item, getShippedPackageNum(item));
}

function initFulfillNumMap() {
  const deliveryMap: Record<string, number> = {};
  deliverableOrderItems.value.forEach((item) => {
    const id = getOrderItemId(item);
    if (id != null) {
      deliveryMap[String(id)] = getRemainingDeliveryNum(item);
    }
  });
  fulfillForm.value.deliveryNumMap = deliveryMap;
}

function refreshFulfillAfterSubmit() {
  fulfillModal.value = false;
  loading.value = true;
  return Promise.all([
    API_Order.getOrderDetail<OrderInfo>(sn.value).then((res) => {
      if (res.success && res.result) {
        const detail = res.result;
        orderInfo.value = detail;
        allowOperation.value = detail.allowOperationVO ?? {};
        data.value = detail.orderItems ?? [];
        typeList.value = detail.order.priceDetailDTO.discountPriceDetail
          ? JSON.parse(JSON.stringify(detail.order.priceDetailDTO.discountPriceDetail))
          : [];
        getContentPrice();
      }
    }),
    getOrderPackages(),
  ]).finally(() => {
    loading.value = false;
    resetFulfillForm(false);
    initFulfillNumMap();
    nextTick(() => {
      fulfillTable.value?.clearSelection?.();
      fulfillFormRef.value?.clearValidate?.();
    });
  });
}

function handleFulfillNumChange(row: OrderItemLine, value?: number | string): void {
  const id = getOrderItemId(row);
  if (!id) return;
  const num = Number(value);
  if (!Number.isFinite(num) || num < 1) return;
  if (!fulfillForm.value.selectedOrderItemIds.includes(id)) {
    fulfillForm.value.selectedOrderItemIds = [...fulfillForm.value.selectedOrderItemIds, id];
    nextTick(() => {
      fulfillTable.value?.toggleRowSelection?.(row, true);
    });
  }
}

function isPartDeliveryRowSelectable(row: OrderItemLine): boolean {
  return getRemainingDeliveryNum(row) > 0;
}

function handleFulfillSelectionChange(selection: OrderItemLine[]): void {
  const selectedIds: Array<string | number> = [];
  selection.forEach((item) => {
    const id = getOrderItemId(item);
    if (!id) return;
    selectedIds.push(id);
    if (fulfillForm.value.deliveryNumMap[String(id)] == null) {
      fulfillForm.value.deliveryNumMap[String(id)] = getRemainingDeliveryNum(item);
    }
  });
  fulfillForm.value.selectedOrderItemIds = selectedIds;
}

function resetFulfillForm(clearMode = true) {
  const mode = clearMode
    ? resolveDefaultFulfillmentMode(allowOperation.value, orderInfo.value?.order?.orderStatus) ||
      "WHOLE"
    : fulfillForm.value.fulfillmentMode;
  fulfillForm.value = {
    fulfillmentMode: mode,
    logisticsNo: "",
    logisticsId: "",
    deliveryRemark: "",
    selectedOrderItemIds: [],
    deliveryNumMap: {},
  };
  nextTick(() => {
    fulfillFormRef.value?.clearValidate?.();
    fulfillTable.value?.clearSelection?.();
  });
}

function openFulfill(presetMode?: string): void {
  resetFulfillForm(true);
  if (presetMode === "SPLIT" || route.query.fulfillMode === "SPLIT") {
    fulfillForm.value.fulfillmentMode = "SPLIT";
  } else {
    const mode = resolveDefaultFulfillmentMode(
      allowOperation.value,
      orderInfo.value?.order?.orderStatus,
    );
    if (mode) fulfillForm.value.fulfillmentMode = mode;
  }
  fulfillModal.value = true;
  getCheckedLogistics();
  getOrderPackages();
}

function buildFulfillPayload() {
  return buildFulfillPayloadFromForm(fulfillForm.value);
}

function submitFulfill() {
  const mode = fulfillForm.value.fulfillmentMode;
  const payload = buildFulfillPayload();
  const validateMsg = validateFulfillForm(mode, payload);
  if (validateMsg) {
    Message.error(validateMsg);
    return;
  }
  if (needsFulfillFormValidate(mode)) {
    fulfillFormRef.value?.validate((valid: boolean) => {
      if (!valid) return;
      doSubmitFulfill(payload);
    });
  } else {
    doSubmitFulfill(payload);
  }
}

function doSubmitFulfill(payload: Record<string, unknown>): void {
  fulfillSubmitting.value = true;
  API_Order.orderFulfill(sn.value, payload)
    .then((res) => {
      if (res.success) {
        Message.success("发货成功");
        refreshFulfillAfterSubmit();
      } else if (res.code === 1003) {
        Message.warning(res.message || "访问过于频繁，请稍后再试");
      }
    })
    .finally(() => {
      fulfillSubmitting.value = false;
    });
}

function getCheckedLogistics() {
  API_Order.getLogisticsChecked<LogisticsOption>().then((res) => {
    if (res.success) {
      checkedLogistics.value = Array.isArray(res.result) ? res.result : [];
    }
  });
}

function getOrderPackages() {
  return API_Order.getPackage<OrderPackage>(sn.value).then((res) => {
    if (res.success) {
      orderPackages.value = Array.isArray(res.result) ? res.result : [];
    }
    initFulfillNumMap();
  });
}

// 获取订单详情
function getDataDetail() {
  loading.value = true;
  API_Order.getOrderDetail<OrderInfo>(sn.value).then((res) => {
    loading.value = false;
    if (res.success && res.result) {
      const detail = res.result;
      orderInfo.value = detail;
      allowOperation.value = detail.allowOperationVO ?? {};
      data.value = detail.orderItems || [];
      const discountDetail = detail.order.priceDetailDTO?.discountPriceDetail;
      typeList.value = discountDetail ? JSON.parse(JSON.stringify(discountDetail)) : [];
      getContentPrice();
      if (isAppointmentOrder.value) {
        loadAppointmentVerification();
      }
      if (
        autoOpenFulfill.value &&
        canShip.value &&
        (route.query.openFulfill || route.query.fulfillMode)
      ) {
        autoOpenFulfill.value = false;
        nextTick(() => openFulfill(queryValue(route.query.fulfillMode)));
      }
    }
  });
}

function modifyRemark() {
  modifyRemarkForm.sellerRemark = orderInfo.value.order.sellerRemark || "";
  sellerRemarkModal.value = true;
}

function modifyRemarkSubmit() {
  modifyRemarkFormRef.value?.validate((valid: boolean) => {
    if (valid) {
      API_Order.modifyOrderRemark(sn.value, modifyRemarkForm).then((res) => {
        if (res.success) {
          Message.success("编辑订单备注成功");
          sellerRemarkModal.value = false;
          getDataDetail();
        }
      });
    }
  });
}

function checkLogistics() {
  logisticsModal.value = true;
  if (orderPackages.value.length > 0) {
    logisticsList();
  } else {
    logistics();
  }
}

function logisticsList() {
  API_Order.getPackage<OrderPackage>(sn.value).then((res) => {
    if (res.success && res.result != null) {
      packageTraceList.value = res.result;
    }
  });
}

function logistics() {
  API_Order.getTraces<PackageTraces>(sn.value).then((res) => {
    if (res.success && res.result != null) {
      logisticsInfo.value = res.result;
    }
  });
}

function toPrint() {
  API_Logistics.getCheckedOn<LogisticsOption>().then((res) => {
    if (res.success && res.result) {
      checkedLogistics.value = res.result;
      faceSheetModal.value = true;
    }
  });
}

function sfPrint() {
  API_Order.getOrderFaceSheet(sn.value, faceSheetForm).then((res) => {
    if (res.success && res.result?.url) {
      const headers = {
        "X-Auth-token": res.result.token ?? "",
      };
      API_Logistics.getShunFengFaceSheet(res.result.url, headers).then((sheetRes) => {
        const blob = new Blob([sheetRes as unknown as BlobPart], {
          type: "application/pdf;charset=utf-8",
        });
        if ("download" in document.createElement("a")) {
          const link = document.createElement("a");
          link.download = `${orderInfo.value.order.sn}.pdf`;
          link.style.display = "none";
          link.href = URL.createObjectURL(blob);
          document.body.appendChild(link);
          link.click();
          URL.revokeObjectURL(link.href);
          document.body.removeChild(link);
        } else {
          // 旧版 IE/Edge 专有 API，标准库里没有声明
          (
            navigator as unknown as {
              msSaveBlob?: (blob: Blob, name: string) => void;
            }
          ).msSaveBlob?.(blob, `${orderInfo.value.order.sn}.pdf`);
        }
      });
    }
  });
}

function toPrints(printWindow: Window | null): void {
  faceSheetModal.value = false;
  if (!someJSONdata.value) {
    printWindow && printWindow.close();
    return;
  }
  const win = printWindow || window.open("", "_blank");
  if (!win) {
    Message.error("无法打开打印窗口，请允许浏览器弹窗");
    return;
  }
  win.document.write(someJSONdata.value);
  win.document.close();
  win.focus();
  Message.success("电子面单发货成功");
  getDataDetail();
  getOrderPackages();
}

function submitFaceSheet() {
  faceSheetFormRef.value?.validate((valid: boolean) => {
    if (valid) {
      const printWindow = window.open("", "_blank");
      API_Order.getOrderFaceSheet(sn.value, faceSheetForm)
        .then((res) => {
          const printTemplate = res.success ? res.result?.printTemplate : undefined;
          if (printTemplate) {
            someJSONdata.value = printTemplate;
            toPrints(printWindow);
          } else {
            printWindow && printWindow.close();
            Message.error("电子面单发货失败！");
          }
        })
        .catch(() => {
          printWindow && printWindow.close();
          Message.error("电子面单发货失败！");
        });
    }
  });
}

function getLogisticsSetting() {
  API_Logistics.getLogisticsSetting().then((res) => {
    if (res.success) {
      logisticsType.value = res.result ?? "";
    }
  });
}
/**
 * 合并同 promotionId 的优惠明细（金额累加）。
 *
 * 原实现用双重循环原地 splice + 递归（length >= 3 时继续调用自身），
 * 优惠明细有 3 组以上不同 promotionId 时会无限递归导致栈溢出，这里改成单次归并。
 */
function getContentPrice() {
  const merged: DiscountPriceItem[] = [];
  typeList.value.forEach((item) => {
    const exist = merged.find((row) => row.promotionId === item.promotionId);
    if (exist) {
      exist.discountPrice = Number(exist.discountPrice || 0) + Number(item.discountPrice || 0);
    } else {
      merged.push({ ...item });
    }
  });
  typeList.value = merged;
}

function selectedRegion(val: RegionSelectPayload): void {
  if (val?.type === "select") {
    const list = Array.isArray(val.data) ? val.data : [];
    const paths = list.map((item) => item.name).join(",");
    const ids = list.map((item) => item.id).join(",");
    addr.value = paths;
    regionId.value = ids;
    addressForm.consigneeAddressPath = paths;
    addressForm.consigneeAddressIdPath = ids;
  } else {
    // 高德地图回调：data 是 { addr, addrId }
    const detail = val?.data && !Array.isArray(val.data) ? val.data : {};
    const detailAddr = detail.addr ?? "";
    const detailId = detail.addrId ?? "";
    addr.value = detailAddr;
    regionId.value = detailId;
    addressForm.consigneeAddressPath = detailAddr;
    addressForm.consigneeAddressIdPath = detailId;
  }
}
//订单日志
function orderLog() {
  orderLogModal.value = true;
}
//订单日志取消
function handelCancel() {
  orderLogModal.value = false;
}

function loadAppointmentVerification() {
  getAppointmentVerificationByOrderSn<AppointmentVerification>(sn.value)
    .then((res) => {
      if (res.success && res.result) {
        appointmentVerification.value = res.result;
      }
    })
    .catch(() => {});
}

function loadEnabledStaff() {
  getEnabledServiceStaff<ServiceStaffOption>()
    .then((res) => {
      if (res.success) {
        enabledStaffList.value = res.result || [];
      }
    })
    .catch(() => {});
}

function orderTake() {
  if (isAppointmentOrder.value) {
    appointmentTakeForm.value = { staffId: "", code: "" };
    loadEnabledStaff();
    loadAppointmentVerification();
    orderTakeModal.value = true;
    nextTick(() => {
      appointmentTakeFormRef.value?.clearValidate?.();
    });
    return;
  }
  orderTakeForm.qrCode = orderInfo.value.order.verificationCode || "";
  orderTakeModal.value = true;
  nextTick(() => {
    orderTakeFormRef.value?.clearValidate?.();
  });
}

function appointmentVerifySubmit() {
  appointmentTakeFormRef.value?.validate((valid: boolean) => {
    if (!valid) return;
    appointmentVerifyLoading.value = true;
    verifyAppointmentCode<AppointmentVerifyResult>({
      code: appointmentTakeForm.value.code,
      staffId: appointmentTakeForm.value.staffId,
    })
      .then((res) => {
        if (!res.success) return;
        const result = res.result || {};
        appointmentTakeForm.value.code = "";
        loadAppointmentVerification();
        if (result.allVerified) {
          if (result.orderCompleted) {
            Message.success("全部核销完成，订单已完成");
            orderTakeModal.value = false;
            getDataDetail();
          } else {
            Message.success("全部核销完成，请在工单中结束服务");
            orderTakeModal.value = false;
            getDataDetail();
          }
        } else {
          Message.success(`核销成功（${result.verifiedCount}/${result.totalCount}）`);
        }
      })
      .finally(() => {
        appointmentVerifyLoading.value = false;
      });
  });
}

function orderTakeSubmit() {
  orderTakeFormRef.value?.validate((valid: boolean) => {
    if (!valid) return;
    API_Order.orderTake(sn.value, orderTakeForm.qrCode).then((res) => {
      if (res.success) {
        Message.success("订单核销成功");
        orderTakeModal.value = false;
        getDataDetail();
      }
    });
  });
}
//打印发货单
function printOrder() {
  printModal.value = true;
}

function printHiddenInfo() {
  printHiddenFlag.value = !printHiddenFlag.value;
}

function printCancel() {
  // printHiddenFlag.value = false;
}

function handlePrintInvoice() {
  printElement("printInfo", "发货单");
}
//弹出修改收货地址框
function editAddress() {
  addressModal.value = true;
  addr.value = orderInfo.value.order.consigneeAddressPath ?? "";
  regionId.value = orderInfo.value.order.consigneeAddressIdPath ?? "";
  addressForm.consigneeName = orderInfo.value.order.consigneeName ?? "";
  addressForm.consigneeMobile = orderInfo.value.order.consigneeMobile ?? "";
  addressForm.consigneeDetail = orderInfo.value.order.consigneeDetail ?? "";
  addressForm.consigneeAddressPath = orderInfo.value.order.consigneeAddressPath ?? "";
  addressForm.consigneeAddressIdPath = orderInfo.value.order.consigneeAddressIdPath ?? "";
}
//修改收货地址
function editAddressSubmit() {
  if (regionId.value === "") {
    Message.error("请选择地址");
    return;
  }
  addressForm.consigneeAddressPath = addr.value;
  addressForm.consigneeAddressIdPath = regionId.value;
  addressFormRef.value?.validate((valid: boolean) => {
    if (valid) {
      API_Order.editOrderConsignee(sn.value, addressForm).then((res) => {
        if (res.success) {
          Message.success("收货地址修改成功");
          addressModal.value = false;
          getDataDetail();
        }
      });
    }
  });
}
</script>
<style lang="scss">
.lineH30 {
  line-height: 30px;
}

.order-log-div {
  line-height: 30px;
  max-height: 500px;
  overflow-y: scroll;
}

.div-express-log {
  max-height: 300px;
  border: solid 1px #e7e7e7;
  background: #fafafa;
  overflow-y: auto;
  overflow-x: auto;
}

.express-log {
  padding: 10px;
  list-style-type: none;

  .time {
    width: 30%;
    float: left;
  }

  .detail {
    width: 60%;
    margin-left: 30px;
    display: inline-block;
  }

  li {
    line-height: 30px;
  }
}

.express-log-name li {
  display: flex;

  span {
    display: flex;
  }
}

.layui-layer-wrap {
  dl {
    border-top: solid 1px #f5f5f5;
    margin-top: -1px;
    overflow: hidden;

    dt {
      font-size: 14px;
      line-height: 28px;
      display: inline-block;
      padding: 8px 1% 8px 0;
      color: #999;
    }

    dd {
      font-size: 14px;
      line-height: 28px;
      display: inline-block;
      padding: 8px 0 8px 8px;
      border-left: solid 1px #f5f5f5;

      .text-box {
        line-height: 40px;
        color: #333;
        word-break: break-all;
      }
    }
  }
}

.order-goods-card {
  overflow-x: hidden;
  max-width: 100%;
}

.order-info-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 24px;
  max-width: 100%;
}

.order-info-col {
  flex: 1 1 280px;
  min-width: 0;
}

.order-fit-wrap {
  width: 100%;
  max-width: 100%;
  overflow: hidden;
}

.order-fit-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.order-fit-table th,
.order-fit-table td {
  border: 1px solid #ebeef5;
  padding: 10px 12px;
  font-size: 14px;
  color: #606266;
  text-align: left;
  vertical-align: middle;
  word-break: break-all;
}

.order-fit-table th {
  background: #f5f7fa;
  color: #909399;
  font-weight: 500;
}

.order-fit-table .is-center {
  text-align: center;
}

.card-secret-cell {
  word-break: break-all;
}

.card-key-copy {
  padding: 0;
  height: auto;
  justify-content: flex-start;
}

.order-goods-cell {
  display: flex;
  align-items: flex-start;
  min-width: 0;
}

.order-goods-img {
  width: 60px;
  height: 60px;
  flex-shrink: 0;
  object-fit: cover;
}

.order-goods-meta {
  margin-left: 13px;
  min-width: 0;
  flex: 1;
}

.order-goods-spec {
  display: inline-block;
  max-width: 100%;
  font-size: 12px;
  color: #999;
  word-break: break-all;
}

.delivery-empty {
  color: #999;
}

.part-delivery-goods-item :deep(.el-form-item__content) {
  line-height: normal;
}

.part-delivery-table-wrap {
  width: 100%;
  min-height: 360px;
  max-height: 520px;
  overflow: auto;
  border: 1px solid #ebeef5;
  border-radius: 4px;

  :deep(.el-table__cell) {
    padding: 18px 0;
  }

  :deep(.el-table__header .el-table__cell) {
    padding: 14px 0;
    font-size: 14px;
  }

  :deep(.el-table__body .el-table__cell) {
    font-size: 14px;
  }
}

.part-delivery-goods {
  display: flex;
  align-items: flex-start;
  padding: 8px 0;
  min-height: 88px;
}

.part-delivery-goods-img {
  width: 80px;
  height: 80px;
  flex-shrink: 0;
  object-fit: cover;
  border-radius: 4px;
}

.part-delivery-goods-info {
  margin-left: 16px;
  min-width: 0;
}

.part-delivery-goods-name {
  line-height: 1.5;
  font-size: 14px;
  word-break: break-all;
}

.part-delivery-goods-spec {
  font-size: 13px;
  color: #999;
  line-height: 1.6;
}

.part-delivery-num-input {
  width: 130px;
}

.package-list {
  margin-top: 12px;
}

.package-title {
  margin-bottom: 8px;
  font-weight: bold;
}

.fulfill-mode-selector {
  margin-bottom: 16px;
}

.fulfill-mode-tip {
  margin-bottom: 12px;
  color: #606266;
}

.delivery-record-card {
  border-radius: 8px;
  border: 1px solid #ebeef5;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.03);

  :deep(.el-card__body) {
    padding: 16px 20px 20px;
  }
}

.delivery-section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f2f5;

  .delivery-section-title-wrap {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .delivery-title-bar {
    width: 3px;
    height: 15px;
    background: #409eff;
    border-radius: 2px;
  }

  .delivery-section-title {
    font-size: 15px;
    font-weight: 600;
    color: #1f2937;
    line-height: 1;
  }

  .delivery-count-badge {
    margin-left: 4px;
    font-size: 12px;
    height: 22px;
    line-height: 20px;
  }
}

.delivery-package-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.delivery-package-item {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #ffffff;
  overflow: hidden;
  transition: all 0.2s ease;

  &:hover {
    border-color: #cbd5e1;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  }

  .pkg-bar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 10px;
    padding: 10px 16px;
    background: #f8fafc;
    border-bottom: 1px solid #e5e7eb;

    .pkg-bar-left {
      display: flex;
      align-items: center;
      flex-wrap: wrap;
      gap: 10px;
    }

    .pkg-index-tag {
      display: inline-flex;
      align-items: center;
      gap: 5px;
      font-size: 13px;
      font-weight: 600;
      color: #1e293b;

      .pkg-icon {
        font-size: 15px;
        color: #3b82f6;
      }
    }

    .pkg-mode-tag {
      font-size: 12px;
      height: 22px;
      line-height: 20px;
      padding: 0 8px;
    }

    .pkg-express-group {
      display: inline-flex;
      align-items: center;
      font-size: 13px;
      background: #f1f5f9;
      padding: 3px 10px;
      border-radius: 4px;
      border: 1px solid #e2e8f0;

      .express-name {
        font-weight: 500;
        color: #334155;
      }

      .express-divider {
        margin: 0 6px;
        color: #94a3b8;
      }

      .express-no-label {
        color: #64748b;
      }

      .express-no {
        font-family: Consolas, Monaco, "Courier New", monospace;
        font-weight: 600;
        color: #0284c7;
        letter-spacing: 0.5px;
      }

      .copy-icon-btn {
        margin-left: 6px;
        cursor: pointer;
        display: inline-flex;
        align-items: center;
        color: #3b82f6;
        transition:
          transform 0.15s ease,
          color 0.15s ease;

        &:hover {
          color: #2563eb;
          transform: scale(1.15);
        }
      }
    }

    .pkg-no-express-group {
      display: inline-flex;
      align-items: center;
      font-size: 13px;
      color: #64748b;

      .no-express-text {
        font-weight: 500;
        color: #475569;
      }

      .no-express-remark {
        color: #94a3b8;
        margin-left: 4px;
      }
    }

    .pkg-bar-right {
      display: flex;
      align-items: center;
      gap: 16px;
      font-size: 12px;

      .pkg-time {
        display: inline-flex;
        align-items: center;
        color: #64748b;

        .clock-icon {
          font-size: 13px;
        }
      }

      .pkg-track-btn {
        font-size: 12px;
        display: inline-flex;
        align-items: center;
        padding: 0;
      }
    }
  }

  .pkg-goods-container {
    padding: 6px 16px;
    background: #ffffff;

    .pkg-goods-row {
      display: flex;
      align-items: center;
      padding: 10px 0;
      border-bottom: 1px dashed #f1f5f9;

      &:last-child {
        border-bottom: none;
      }

      .pkg-goods-img-box {
        width: 46px;
        height: 46px;
        flex-shrink: 0;
        border-radius: 6px;
        border: 1px solid #e2e8f0;
        overflow: hidden;
        background: #f8fafc;
        display: flex;
        align-items: center;
        justify-content: center;

        .pkg-goods-img {
          width: 100%;
          height: 100%;
          object-fit: cover;
          display: block;
        }
      }

      .pkg-goods-detail {
        flex: 1;
        min-width: 0;
        margin-left: 12px;
        margin-right: 16px;

        .pkg-goods-title {
          font-size: 13px;
          font-weight: 500;
          color: #1e293b;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          line-height: 1.4;
        }

        .pkg-goods-specs {
          margin-top: 3px;
          font-size: 12px;
          color: #64748b;
          background: #f8fafc;
          display: inline-block;
          padding: 1px 6px;
          border-radius: 3px;
          border: 1px solid #edf2f7;
          line-height: 1.4;
        }
      }

      .pkg-goods-num-col {
        flex-shrink: 0;
        display: flex;
        flex-direction: column;
        align-items: flex-end;
        gap: 2px;

        .pkg-num-label {
          font-size: 11px;
          color: #94a3b8;
        }

        .pkg-num-val {
          font-size: 14px;
          font-weight: 600;
          color: #0f172a;
          letter-spacing: 0.5px;
        }
      }
    }
  }

  .pkg-logistics-footer {
    padding: 9px 16px;
    background: #f8fafc;
    border-top: 1px solid #f1f5f9;

    .pkg-trace-content {
      display: flex;
      align-items: center;
      flex-wrap: wrap;
      gap: 10px;
      font-size: 12px;
      line-height: 1.5;

      .trace-status-tag {
        font-size: 11px;
        height: 20px;
        line-height: 18px;
        padding: 0 6px;
      }

      .trace-time {
        color: #64748b;
        font-family: Consolas, Monaco, monospace;
      }

      .trace-desc {
        color: #334155;
        font-weight: 500;
        flex: 1;
        min-width: 160px;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }

      .trace-more-btn {
        font-size: 12px;
        padding: 0;
        margin-left: auto;
      }
    }
  }
}

.package-item-line {
  line-height: 1.8;
}

.delivery-remark-text {
  color: #909399;
  margin-left: 4px;
}

.flex-card {
  display: flex;
  height: 600px;
}

.card-item {
  margin: 5px 0;
}

.flex-card-left {
  flex: 4;
  //background: #f8f8f8;
}

.flex-card-right {
  flex: 6;
}

.search {
  max-width: 100%;
  overflow-x: clip;

  .operation {
    margin-bottom: 2vh;
  }

  .select-clear {
    margin-left: 10px;
  }

  .div-item {
    line-height: 35px;
    display: flex;

    > .div-item-left {
      width: 80px;
    }

    > .div-item-right {
      flex: 1;
      word-break: break-all;
    }
  }

  .div-status-right {
    margin-top: 20px;
    margin-left: 30px;
    font-size: 20px;
  }

  .page {
    margin-top: 2vh;
  }

  button {
    margin-left: 5px;
  }

  .goods-total {
    box-sizing: border-box;
    padding: 20px;
    height: auto;
    width: 100%;
    max-width: 100%;
    overflow: hidden;

    ul {
      margin: 0 10px 0 auto;
      display: flex;
      flex-direction: column;
      align-items: flex-end;
      list-style-type: none;
      max-width: 100%;
    }

    li {
      display: flex;
      justify-content: flex-end;
      gap: 12px;
      max-width: 100%;
    }

    .label {
      font-size: 14px;
      text-align: right;
    }

    .txt {
      min-width: 88px;
      font-size: 14px;
      text-align: right;
      font-family: verdana;
    }

    .flowPrice {
      color: #cc0000;
      font-size: 22px;
    }
  }

  .el-card {
    border: none;
    border-radius: 8px;
    box-shadow:
      0 1px 2px rgba(17, 24, 39, 0.04),
      0 2px 8px rgba(17, 24, 39, 0.06);
  }

  .div-item > .div-item-left {
    color: #909399;
  }

  .order-toolbar {
    display: flex;
    align-items: center;

    .toolbar-right {
      margin-left: auto;
    }
  }

  .info-group-title {
    display: flex;
    align-items: center;
    gap: 7px;
    margin-bottom: 6px;
    font-size: 14px;
    font-weight: 600;
    color: #303133;

    &::before {
      content: "";
      width: 3px;
      height: 13px;
      border-radius: 2px;
      background: var(--el-color-primary);
    }
  }

  .order-fit-table tbody tr:hover td {
    background: #f7f8fa;
  }

  .order-goods-img {
    border: 1px solid #f0f0f0;
    border-radius: 6px;
  }

  .order-goods-spec {
    padding: 1px 6px;
    margin-right: 6px;
    background: #f4f4f5;
    border-radius: 4px;
  }

  .total-row {
    margin-top: 8px;
    padding: 6px 10px;
    background: #fef0f0;
    border-radius: 6px;
  }

  .discount-detail-row {
    .label,
    .txt {
      font-size: 12px;
      color: #909399;
    }

    .label {
      padding-left: 16px;
      position: relative;

      &::before {
        content: "└";
        position: absolute;
        left: 4px;
        color: #c0c4cc;
      }
    }
  }
}

.f14 {
  font-size: 14px;
  color: #333;
}

.printgoodtitle {
  font-size: 14px;
  line-height: 1.5;
  margin-top: 15px;
  color: #333;
}

.printgoodinfo {
  // font-size: 14px;
  // background: #f2f2f2;
  // border-bottom:2px solid #333 ;
  padding: 10px;
  overflow: hidden;
  color: #333;

  .printgooditem {
    border-bottom: 1px solid #e8eaec;
    display: flex;
    align-items: flex-start;
    overflow: hidden;
    line-height: 30px;
    margin-bottom: 10px;
    padding-bottom: 10px;

    .printgoodname {
      flex: 1;
      overflow: hidden;

      .printgoodguid {
        font-size: 12px;
        color: #999999;
        line-height: 1.5;

        .printgoodguiditem {
          margin-right: 10px;
        }
      }
    }

    .printgoodprice {
      width: 135px;
      margin-left: 15px;
    }

    .printgoodnumber {
      width: 85px;
      margin-left: 15px;
    }
  }
}

@media print {
  @page {
    size: auto;
    margin: 3mm;
  }

  html,
  body {
    height: inherit;
  }
}
</style>
