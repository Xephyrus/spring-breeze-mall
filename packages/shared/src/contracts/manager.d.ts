/**
 * 本文件由 scripts/gen-api-contracts.mjs 从 docs/openapi/*.json 生成，不要手改。
 *
 * 重新生成：pnpm api:types
 * 校验最新：pnpm api:types:check（CI 会跑）
 */

export interface paths {
    "/manager/appointment/orders/{orderSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getOrderExtDetail"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/appointment/orders/{orderSn}/no-show-refund": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["noShowRefund"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/appointment/orders/{orderSn}/platform-refund": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["platformRefund"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/appointment/settings": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSettings"];
        put: operations["saveSettings"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/appointment/work-orders": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["pageWorkOrders"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/broadcast/commodity": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_20"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/broadcast/studio": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_19"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/broadcast/studio/recommend/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["recommend"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/broadcast/studio/{studioId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["studioInfo"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/common/file": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getFileList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/common/file/delete/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delete_15"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/common/file/rename": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["upload_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/common/fileDirectory": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSceneFileList"];
        put: operations["editSceneFileList"];
        post: operations["addSceneFileList"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/common/fileDirectory/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["deleteSceneFileList"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/common/region/allCity": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getAllCity"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/common/region/item/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getItem_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/common/region/name": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getItemByLastName"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/common/region/region": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getRegion"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/common/site": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["baseSetting"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/common/site/theme": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["themeSetting"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/common/slider/{verificationEnums}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSliderImage"];
        put?: never;
        post: operations["verificationImage"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/common/upload/file": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["upload"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/cash/audit/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["audit_5"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/cash/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_40"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/cash/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_44"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/cash/queryExport": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["queryExport"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/customerRelation": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_18"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/customerRelation/log/page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["logPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/customerRelation/rebind": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["rebind"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/customerRelation/unbind": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["unbind"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/customerRelation/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["detail_5"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/customerRelation/{id}/logs": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["logs_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/distribution/audit/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["audit_3"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/distribution/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_43"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/distribution/member": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["createMember"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/distribution/member/batchGrade": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["batchUpdateGrade"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/distribution/member/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateMember"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/distribution/memberDetail/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getMemberDetail"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/distribution/memberExport": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportMembers"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/distribution/memberPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getMemberPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/distribution/resume/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["resume"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/distribution/retreat/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["retreat"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/distribution/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["update_27"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/goods/audit": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["audit_2"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/goods/delByIds/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_17"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/goods/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_42"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/grade": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["list_4"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/grade/batch": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["saveAll"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/grade/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delete_14"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/gradeHistory": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_17"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/memberImport/batch": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["pageBatches"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/memberImport/batch/{batchId}/failExport": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["downloadFailItems"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/memberImport/batch/{batchId}/items": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["pageItems"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/memberImport/import": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["importExcel"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/memberImport/template": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["downloadTemplate"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/order/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_39"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/order/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_41"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/order/reprocess/{orderSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["reprocessRewards"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/recruit/application/audit/{applicationId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["audit_1"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/recruit/plan": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["savePlan"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/recruit/plan/current": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["currentPlan"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/recruit/plan/publish/{planId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["publish"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/recruit/plan/published": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["publishedPlan"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/setting/v2/customer": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCustomer"];
        put: operations["putCustomer"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/setting/v2/featured-goods": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getFeaturedGoods"];
        put: operations["putFeaturedGoods"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/setting/v2/invite-card": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getInviteCard"];
        put: operations["putInviteCard"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/setting/v2/promotion-poster": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getPromotionPoster"];
        put: operations["putPromotionPoster"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/setting/v2/recruit": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getRecruit"];
        put: operations["putRecruit"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/setting/v2/settlement": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSettlement"];
        put: operations["putSettlement"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/distribution/walletLog": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_16"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/finance/bill-list/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportBillList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/finance/bill/batchDownload": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["batchDownloadBills"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/finance/payment-flow/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportPaymentFlow"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/finance/refund-flow/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportRefundFlow"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/finance/report/payment-method": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["paymentMethod"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/finance/report/payment-method/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportPaymentMethod"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/finance/report/platform": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["platformReport"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/finance/report/platform/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportPlatformReport"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/finance/report/settlement-ledger": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["settlementLedger"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/finance/report/settlement-ledger/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportSettlementLedger"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/finance/report/store-settlement": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["storeSettlement"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/finance/report/store-settlement/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportStoreSettlement"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/finance/wallet-log/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportWalletLog"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/brand": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["save_18"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/brand/all": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getAll_4"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/brand/delByIds/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_16"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/brand/disable/{brandId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["disable_3"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/brand/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_38"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/brand/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_40"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/brand/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["update_26"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/category": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateCategory"];
        post: operations["saveCategory"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/category/allChildren": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["list_3"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/category/disable/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["disable_2"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/category/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_15"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/category/{parentId}/all-children": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["list_2"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/categoryBrand/{brandId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getBrandCategory"];
        put?: never;
        post: operations["saveBrandCategory"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goods/auth": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["auth"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goods/auth/list": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getAuthPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goods/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_37"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goods/goodsNumber": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getGoodsNumVO"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goods/list": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_39"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goods/schedule/market/{goodsId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["cancelSchedule"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goods/search-param/rebuild": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["submitSearchParamRebuild"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goods/search-param/rebuild/status": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSearchParamRebuildStatus"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goods/search-param/rebuild/{goodsId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["rebuildSearchParamByGoodsId"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goods/sku/list": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSkuByPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goods/under": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["underGoods"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goods/up": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["unpGoods"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goods/virtualSales": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["batchUpdateVirtualSales"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goods/virtualSales/{skuId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateVirtualSales"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goodsGroup": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["add_13"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goodsGroup/delete/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delete_13"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goodsGroup/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_36"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goodsGroup/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_38"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goodsGroup/update/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["update_25"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goodsGroup/{groupId}/goods": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["addGoods"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goodsGroup/{groupId}/goods/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getGoodsByGroup"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goodsUnit": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_8"];
        put?: never;
        post: operations["save_17"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goodsUnit/delete/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delete_12"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goodsUnit/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getById_4"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/goodsUnit/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["update_24"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/parameters": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_3"];
        put: operations["update_23"];
        post: operations["save_3"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/parameters/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_15"];
        put?: never;
        post?: never;
        delete: operations["delById_1"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/specs": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_2"];
        put: operations["update_22"];
        post: operations["save_2"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/goods/specs/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["detail_4"];
        put?: never;
        post?: never;
        delete: operations["delById"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/hotwords/hotwords": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getHotWords"];
        put?: never;
        post: operations["setHotWords"];
        delete: operations["deleteWords"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/hotwords/hotwords/history": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["deleteWords_2"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/hotwords/hotwords/statistics": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["deleteWords_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/block/page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["liveBlockPage"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/block/user": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["blockUser"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/block/user/unblock": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["unblockUser"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/coupon/batch": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["saveBatch_1"];
        delete: operations["removeBatch_1"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/coupon/list/{liveId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByLiveId_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/coupon/recommend/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["setRecommend_1"];
        post?: never;
        delete: operations["cancelRecommend_1"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/coupon/{couponId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByCouponId"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/goods/batch": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["saveBatch"];
        delete: operations["removeBatch"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/goods/cache/{liveId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByCache"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/goods/ids": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByIds"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/goods/list/{liveId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByLiveId"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/goods/popularity/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getPopularity_1"];
        put: operations["setPopularity"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/goods/recommend/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["setRecommend"];
        post?: never;
        delete: operations["cancelRecommend"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/goods/set/popularity/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["getPopularity"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/goods/show": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["batchUpdateShowStatus"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/goods/sold-out/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["setSoldOut"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/goods/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getById_3"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/message/auth": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["authMessage"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/message/page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_37"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/message/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getById_2"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/message/{liveId}/{userId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["removeByUserId"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/order/page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["queryLiveOrder"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/order/statistics": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["statistics"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/room": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["save_16"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/room/end/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["endLiveStream"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/room/list": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/room/page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_36"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/room/polling/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["pollingData"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/room/start/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["startLiveStream"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/room/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getById"];
        put: operations["update_21"];
        post?: never;
        delete: operations["delete_4"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/user/edit/mute": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["muteUser"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/live/user/page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_35"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/address": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["editShippingAddress"];
        post: operations["addShippingAddress"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/address/delById/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delShippingAddressById"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/address/{memberId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_34"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/benefit": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["add_12"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/benefit/delete/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delete_11"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/benefit/deliveries": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["deliveries"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/benefit/deliveries/{id}/retry": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["retry_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/benefit/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_35"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/benefit/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_33"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/benefit/grantRecords/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["grantRecordsGetByPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/benefit/list": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["list_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/benefit/state/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateState_1"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/benefit/types": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["types"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/benefit/update/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["update_20"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/evaluation/delete/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["delete_3"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/evaluation/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_34"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/evaluation/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_32"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/evaluation/updateStatus/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["updateStatus_2"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/evaluation/updateTop/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateTop"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGrade": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["add_11"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGrade/delete/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delete_10"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGrade/experience/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getExperienceByPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGrade/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_33"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGrade/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_31"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGrade/share/buy/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getShareBuyLogByPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGrade/share/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getShareLogByPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGrade/state/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateState"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGrade/update/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["update_19"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGrade/{gradeId}/benefits": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getBenefits"];
        put: operations["setBenefits"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGroup": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["add_10"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGroup/delete/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delete_9"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGroup/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_32"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGroup/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_30"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGroup/update/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["update_18"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGroup/user/{memberId}/groups": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["setUserGroups"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGroup/users/groups": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["setUsersGroups"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGroup/{groupId}/user/{memberId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["removeUser"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberGroup/{groupId}/users": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getGroupUsers"];
        put?: never;
        post: operations["addUsers"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberPointsHistory/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_29"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberPointsHistory/getMemberPointsHistoryVO": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getMemberPointsHistoryVO"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/memberPointsHistory/queryMemberPointsStatistics": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["queryMemberPointsStatistics"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/paid/config": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["config"];
        put: operations["save_1"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/paid/discount-skus": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["discountSkus"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/paid/orders": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["orders"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/paid/resources": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["resources"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/member/paid/sku-import": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["importSkus"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/memberNotice": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["deleteAll"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/memberNotice/page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_28"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/memberNotice/read/all": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["readAll"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/memberNotice/read/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["read"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/memberNotice/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_14"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/memberNotice/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_31"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/memberNoticeLog/delByIds/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_13"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/memberNoticeLog/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_30"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/memberNoticeLog/getAll": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getAll_3"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/memberNoticeLog/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_27"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/memberNoticeLog/insertOrUpdate": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["saveOrUpdate_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/memberNoticeSenter/delByIds/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_12"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/memberNoticeSenter/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_29"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/memberNoticeSenter/getAll": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getAll_2"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/memberNoticeSenter/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_26"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/memberNoticeSenter/insertOrUpdate": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["saveOrUpdate"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/serviceNotice": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["save_15"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/serviceNotice/page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_25"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/serviceNotice/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_11"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/message/serviceNotice/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_13"];
        put?: never;
        post: operations["update_28"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/afterSale/afterSaleNumVO": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getAfterSaleNumVO"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/afterSale/exportAfterSaleOrder": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportAfterSaleOrder"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/afterSale/get/{sn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_28"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/afterSale/getDeliveryTraces/{sn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getDeliveryTraces"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/afterSale/getStoreAfterSaleAddress/{sn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getStoreAfterSaleAddress"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/afterSale/page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_24"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/afterSale/refund/{afterSaleSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["refund"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/afterSale/review/{afterSaleSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["review"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/afterSaleReason": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["save_14"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/afterSaleReason/delByIds/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_10"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/afterSaleReason/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_23"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/afterSaleReason/update/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["update_17"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/afterSaleReason/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_27"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/bill/downLoad/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["downLoadDeliverExcel"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/bill/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_26"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/bill/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_22"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/bill/pay/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["pay"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/bill/{id}/getStoreFlow": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getStoreFlow"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/complain": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_10"];
        put: operations["update_16"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/complain/communication": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["addCommunication"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/complain/complete/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["complete"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/complain/status": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateStatus_1"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/complain/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_25"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/order": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["queryMineOrder"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/order/getTraces/{orderSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["getTraces"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/order/orderNum": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getOrderNumVO"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/order/queryExportOrder": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["queryExportOrder"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/order/update/{orderSn}/consignee": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["consignee"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/order/update/{orderSn}/price": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateOrderPrice"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/order/wechat": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_14"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/order/wechat/orderNum": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["counts"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/order/wechat/{orderSn}/logs": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["logs"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/order/wechat/{orderSn}/retry": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["retry"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/order/{orderSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["detail_3"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/order/{orderSn}/cancel": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["cancel"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/order/{orderSn}/pay": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["payOrder"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/order/{orderSn}/sellerRemark": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["sellerRemark"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/orderLog/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_24"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/orderLog/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_21"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/paymentLog": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_20"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/refundLog": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_19"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/order/refundLog/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_23"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/appVersion": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_7"];
        put?: never;
        post: operations["add_9"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/appVersion/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["edit_6"];
        post?: never;
        delete: operations["delete_2"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/article": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["save_12"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/article/delByIds/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_9"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/article/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_18"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/article/type/{type}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByType"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/article/update/status/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateStatus"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/article/update/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["update_15"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/article/updateArticle/{type}/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateArticle"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/article/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_22"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/articleCategory": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["save_13"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/articleCategory/all-children": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["allChildren"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/articleCategory/update/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["update_14"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/articleCategory/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getArticleCategory"];
        put?: never;
        post?: never;
        delete: operations["deleteById"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/customWords": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateCustomWords"];
        post: operations["addCustomWords"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/customWords/page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCustomWords"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/customWords/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["deleteCustomWords"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/feedback": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_13"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/feedback/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getFeedback"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/logistics": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["save_11"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/logistics/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_17"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/logistics/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_9"];
        put: operations["update_13"];
        post?: never;
        delete: operations["delAllByIds"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/memberMessage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByCondition_3"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/message": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByCondition"];
        put?: never;
        post: operations["sendMessage"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/message/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["deleteMessage"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/pageData/add": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["addPageData"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/pageData/pageDataList": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["pageDataList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/pageData/release/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["release"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/pageData/remove/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["remove"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/pageData/update/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updatePageData"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/pageData/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getPageData"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/sensitiveWords": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_6"];
        put?: never;
        post: operations["add_8"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/sensitiveWords/delByIds/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_8"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/sensitiveWords/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_8"];
        put: operations["edit_5"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/storeMessage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByCondition_2"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/verificationSource": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_5"];
        put?: never;
        post: operations["save_10"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/verificationSource/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_7"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/other/verificationSource/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_7"];
        put: operations["update_12"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/member": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage"];
        put: operations["update_11"];
        post: operations["save"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/member/num": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_16"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/member/recycle": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getRecyclePage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/member/recycle/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["purgeRecycleMember"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/member/recycle/{id}/restore": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["restoreRecycleMember"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/member/updateMemberPoint": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateMemberPoint"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/member/updateMemberStatus": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateMemberStatus"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/member/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_21"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/user/admin/edit": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["edit_4"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/user/edit": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["editOwner"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/user/editPassword": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["editPassword"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/user/enable/{userId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["disable_1"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/user/getByCondition": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByCondition_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/user/info": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getUserInfo"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/user/login": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["login"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/user/logout": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["logout"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/user/refresh/{refreshToken}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["refreshToken"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/user/register": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["register"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/user/resetPassword/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["resetPassword"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/passport/user/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_6"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/payment/success-page/goods": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["goods_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/payment/success-page/preview": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["preview"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/department": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_4"];
        put?: never;
        post: operations["save_9"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/department/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_5"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/department/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_6"];
        put: operations["update_10"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/departmentRole/{departmentId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_5"];
        put: operations["update_9"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/menu": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["searchPermissionList_1"];
        put?: never;
        post: operations["add_7"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/menu/memberMenu": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["memberMenu"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/menu/tree": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getAllMenuList_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/menu/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delByIds_3"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/menu/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["edit_3"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/role": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["add_5"];
        put?: never;
        post: operations["add_6"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/role/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delByIds_2"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/role/{roleId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["edit_2"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/roleMenu/{roleId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_12"];
        put?: never;
        post: operations["save_8"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/storeMenu": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["searchPermissionList"];
        put?: never;
        post: operations["add_4"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/storeMenu/tree": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getAllMenuList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/storeMenu/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delByIds_1"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/storeMenu/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["edit_1"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/permission/userRole/{userId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_4"];
        put: operations["update_8"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/procurement/damage-report/page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_12"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/procurement/damage-report/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_20"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/procurement/damage-report/{id}/items": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["items_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/procurement/inbound": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_11"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/procurement/inbound/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["detail_2"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/procurement/inbound/{id}/items": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["items"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/procurement/inventory-count/page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_10"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/procurement/inventory-count/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_19"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/procurement/inventory-count/{id}/download": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["download"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/procurement/inventory-count/{id}/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["export_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/procurement/inventory-count/{id}/items/page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["itemsPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/procurement/order": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_9"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/procurement/order/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["detail_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/procurement/reason": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_1"];
        put: operations["update_7"];
        post: operations["add_2"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/procurement/reason/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delete_8"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/bargain-goods": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getBargainActivityPage"];
        put: operations["updatePointsGoods_1"];
        post: operations["add_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/bargain-goods/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delete_7"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/bargain-goods/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getPointsGoodsDetail_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/coupon": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCouponList"];
        put: operations["updateCoupon"];
        post: operations["addCoupon"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/coupon/member/cancellation/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["cancellation"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/coupon/member/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_15"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/coupon/received": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getReceiveByPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/coupon/status": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateCouponStatus_1"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/coupon/{couponId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCoupon"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/coupon/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_4"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/couponActivity": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCouponActivityPage"];
        put?: never;
        post: operations["addCouponActivity"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/couponActivity/package/qrcode/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCouponPackageQrCode"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/couponActivity/{couponActivityId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCouponActivity"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/couponActivity/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["updateStatus_3"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/fullDiscount": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCouponList_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/fullDiscount/status/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateCouponStatus"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/fullDiscount/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCouponDetail"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/giftCardCash/activity": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["pageActivity"];
        put?: never;
        post: operations["saveActivity"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/giftCardCash/activity/{activityId}/batchCreate": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["batchCreate"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/giftCardCash/activity/{activityId}/issueImport": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["issueImportByActivity"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/giftCardCash/activity/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getActivity"];
        put: operations["updateActivity"];
        post?: never;
        delete: operations["deleteActivity"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/giftCardCash/createBatch": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["pageCreateBatch"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/giftCardCash/createBatch/{createBatchId}/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportCreateBatch"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/giftCardCash/credential": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["pageCredential"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/giftCardCash/issue/template": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["downloadIssueTemplate"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/giftCardCash/issueBatch": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["pageIssueBatch"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/giftCardCash/usageRecord": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["pageUsageRecord"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/group-buy": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getGroupBuyByPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/group-buy/goods/{groupBuyId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getGroupBuyGoodsByPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/group-buy/status/{groupBuyIds}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["openGroupBuy"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/group-buy/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_18"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/lottery": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["activities"];
        put?: never;
        post: operations["configure"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/lottery/records": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["records"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/lottery/{id}/status": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["status_1"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/pointsGoods": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getPointsGoodsPage"];
        put: operations["updatePointsGoods"];
        post: operations["addPointsGoods"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/pointsGoods/status/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updatePointsGoodsStatus"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/pointsGoods/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delete_6"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/pointsGoods/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getPointsGoodsDetail"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/pointsGoodsCategory": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page"];
        put: operations["update_6"];
        post: operations["add"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/pointsGoodsCategory/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getById_1"];
        put?: never;
        post?: never;
        delete: operations["delete_5"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/promotion/current": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCurrentPromotion"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/promotion/{promotionId}/goods": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getPromotionGoods"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/seckill": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getAll"];
        put: operations["updateSeckill"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/seckill/apply": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSeckillApply"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/seckill/apply/{seckillId}/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["deleteSeckillApply"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/seckill/init": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["addSeckill"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/seckill/status/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateSeckillStatus"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/promotion/seckill/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_17"];
        put?: never;
        post?: never;
        delete: operations["deleteSeckill"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/log": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAll"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/log/getAllByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getAllByPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/log/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delByIds"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/messageTemplate/notice": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateNotice"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/messageTemplate/page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_8"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/messageTemplate/sms": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateSms"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/messageTemplate/switch": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateSwitch"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/messageTemplate/wechat-mp": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateWechatMp"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/messageTemplate/wechat-oa": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateWechatOa"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/noticeMessage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getPage_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/noticeMessage/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_3"];
        put: operations["updateNoticeTemplate"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/noticeMessage/{id}/email/{status}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["emailStatus"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/noticeMessage/{id}/{status}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["status"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/region/item/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getItem"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/region/save": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["save_7"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/region/sync": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["synchronizationData"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/region/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_3"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/region/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_2"];
        put: operations["update_5"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/setting/get/{key}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["settingGet"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/setting/put/{key}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["saveConfig"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/settingx/paymentSupport": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["paymentForm"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/timed-task": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["list"];
        put: operations["update_4"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/setting/timed-task/trigger/{taskId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["trigger"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/deposit/balanceDistribution": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["balanceDistribution"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/deposit/rechargeAmountDistribution": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["rechargeAmountDistribution"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/deposit/rechargeTimesDistribution": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["rechargeTimesDistribution"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/distribution": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["overview_5"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/distribution/rank/distributor": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["topDistributors"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/distribution/rank/goods": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["topGoods"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/distribution/v2/behavior": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["behavior"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/distribution/v2/goods": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["goods"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/distribution/v2/overview": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["overview_6"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/goods": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_14"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/goods/getCategoryByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCategoryByPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/goods/overview": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["overview_4"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/goods/rank/refund": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["refundRank"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/goods/rank/sales": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["salesRank"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/index": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["index"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/index/goodsStatistics": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["goodsStatistics"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/index/notice": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["notice"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/index/storeStatistics": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["storeStatistics"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/index/trend": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["trend"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/marketing": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["overview_3"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/member": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/member/analysis": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["analysis"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/member/distribution/gender": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["genderDistribution"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/member/distribution/region": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["regionDistribution"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/member/overview": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["overview_2"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/member/trend": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["newMemberTrend"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/order": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["statisticsChart"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/order/order": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["order"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/order/overview": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["overview_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/order/refund": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["refund_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/order/tradeTrend": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["tradeTrend"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/overview": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["overViewDataVO"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/overview/businessComposition": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["businessCompositionDataVO"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/overview/source": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["sourceDataVOList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/points": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["overview"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/points/distribution": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["distribution"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/points/identityStat": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["identityStat"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/points/sourceDistribution": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["sourceDistribution"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/refundOrder/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_13"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/refundOrder/getPrice": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getPrice"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/report/goods-comparison": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["goodsComparison"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/report/goods-comparison/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportGoodsComparison"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/report/goods-sales-summary": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["goodsSalesSummary"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/report/goods-sales-summary/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportGoodsSalesSummary"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/report/sales-order-detail": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["salesOrderDetail"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/report/sales-order-detail/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportSalesOrderDetail"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/report/store-performance": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["storePerformance"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/report/store-performance/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportStorePerformance"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/view/list": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_12"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/view/online/current": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["currentNumberPeopleOnline"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/view/online/distribution": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["memberDistribution"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/statistics/view/online/history": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["history"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/store/store": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_11"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/store/store/add": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["add_3"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/store/store/all": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getAll_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/store/store/audit/{id}/{passed}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["audit"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/store/store/clerk/{storeId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["clerkPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/store/store/disable/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["disable"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/store/store/edit/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["edit"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/store/store/enable/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["enable"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/store/store/get/detail/{storeId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["detail"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/store/store/managementCategory/{storeId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["firstCategory"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/store/store/store/to/clerk": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["storeToClerk"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/store/store/{memberId}/member": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByMemberId"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/trade/receipt": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wallet/log": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_10"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wallet/recharge": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_9"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wallet/wallet": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_16"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wallet/wallet/increase": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["increase"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wallet/withdrawApply": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_3"];
        put?: never;
        post: operations["audit_4"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wechat/wechatMPMessage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_2"];
        put?: never;
        post: operations["save_6"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wechat/wechatMPMessage/init": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["init_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wechat/wechatMPMessage/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_2"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wechat/wechatMPMessage/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_1"];
        put: operations["update_3"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wechat/wechatMessage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_1"];
        put?: never;
        post: operations["save_5"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wechat/wechatMessage/init": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["init"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wechat/wechatMessage/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds_1"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wechat/wechatMessage/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get"];
        put: operations["update_2"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wxchannels/category": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_7"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wxchannels/category/submit": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["submit"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wxchannels/category/third": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["third"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wxchannels/category/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["update_1"];
        post?: never;
        delete: operations["delete_1"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wxchannels/goods": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_6"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wxchannels/goods/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["update"];
        post?: never;
        delete: operations["delete"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wxchannels/order": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_5"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wxchannels/order/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_15"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wxchannels/overview/daily": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["daily"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wxchannels/overview/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["export"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wxchannels/overview/summary": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["summary"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wxchannels/refund": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_4"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wxchannels/refund/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_14"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/manager/wxchannels/setting": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_11"];
        put?: never;
        post: operations["save_4"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
}
export type webhooks = Record<string, never>;
export interface components {
    schemas: {
        AdminStoreApplyDTO: {
            companyAddress: string;
            companyAddressIdPath?: string;
            companyAddressPath?: string;
            /** Format: email */
            companyEmail?: string;
            companyName: string;
            companyPhone?: string;
            ddCode?: string;
            employeeNum?: string;
            goodsManagementCategory?: string;
            legalId: string;
            legalName: string;
            legalPhoto: string;
            licencePhoto: string;
            licenseNum: string;
            linkName: string;
            linkPhone: string;
            memberId?: string;
            /** Format: double */
            registeredCapital?: number;
            salesConsigneeAddressId?: string;
            salesConsigneeAddressPath?: string;
            salesConsigneeDetail?: string;
            salesConsigneeMobile?: string;
            salesConsigneeName?: string;
            scope?: string;
            selfOperated?: boolean;
            settlementBankAccountName: string;
            settlementBankAccountNum: string;
            settlementBankBranchName: string;
            settlementBankJointName: string;
            settlementCycle?: string;
            storeAddressDetail?: string;
            storeAddressIdPath?: string;
            storeAddressPath?: string;
            storeCenter?: string;
            storeDesc: string;
            storeLogo?: string;
            storeName: string;
        };
        AdminUser: {
            avatar?: string;
            departmentId?: string;
            description?: string;
            email?: string;
            id?: string;
            isSuper?: boolean;
            mobile?: string;
            nickName?: string;
            password?: string;
            roleIds?: string;
            status?: boolean;
            username?: string;
        };
        AdminUserDTO: {
            avatar?: string;
            departmentId?: string;
            description?: string;
            email?: string;
            id?: string;
            isSuper?: boolean;
            mobile?: string;
            nickName?: string;
            password?: string;
            username?: string;
        };
        AdminUserVO: {
            avatar?: string;
            /** Format: date-time */
            createTime?: string;
            departmentId?: string;
            departmentTitle?: string;
            description?: string;
            email?: string;
            id?: string;
            isSuper?: boolean;
            menus?: components["schemas"]["Menu"][];
            mobile?: string;
            nickName?: string;
            roleIds?: string;
            roles?: components["schemas"]["Role"][];
            status?: boolean;
            username?: string;
        };
        AfterSaleAllowOperation: {
            buyerConfirm?: boolean;
            cancel?: boolean;
            confirm?: boolean;
            refund?: boolean;
            returnGoods?: boolean;
            rog?: boolean;
        };
        AfterSaleNumVO: {
            /** Format: int32 */
            applyNum?: number;
            /** Format: int32 */
            buyerCancelNum?: number;
            /** Format: int32 */
            buyerReturnNum?: number;
            /** Format: int32 */
            completeNum?: number;
            /** Format: int32 */
            passNum?: number;
            /** Format: int32 */
            refuseNum?: number;
            /** Format: int32 */
            sellerConfirmNum?: number;
            /** Format: int32 */
            sellerTerminationNum?: number;
            /** Format: int32 */
            waitRefundNum?: number;
        };
        AfterSaleReason: {
            id?: string;
            reason: string;
            /** @enum {string} */
            serviceType: "CANCEL,RETURN_GOODS,RETURN_MONEY,COMPLAIN";
        };
        AfterSaleReasonVO: {
            /** Format: date-time */
            createTime?: string;
            id?: string;
            reason?: string;
            serviceType?: string;
        };
        AfterSaleSearchParams: {
            actualRefundPrice?: string;
            applyRefundPrice?: string;
            /** Format: date-time */
            endDate?: string;
            flowPrice?: string;
            goodsName?: string;
            keywords?: string;
            memberName?: string;
            notConvert?: boolean;
            order?: string;
            orderSn?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            /** @enum {string} */
            serviceStatus?: "APPLY,PASS,REFUSE,BUYER_RETURN,SELLER_RE_DELIVERY,BUYER_CONFIRM,SELLER_CONFIRM,COMPLETE";
            /** @enum {string} */
            serviceType?: "CANCEL,RETURN_GOODS,EXCHANGE_GOODS,REISSUE_GOODS";
            sn?: string;
            sort?: string;
            /** Format: date-time */
            startDate?: string;
            storeId?: string;
            storeName?: string;
        };
        AfterSaleVO: {
            accountType?: string;
            /** Format: double */
            actualRefundPrice?: number;
            afterSaleAllowOperationVO?: components["schemas"]["AfterSaleAllowOperation"];
            afterSaleImage?: string;
            /** Format: double */
            applyRefundPrice?: number;
            auditRemark?: string;
            bankAccountName?: string;
            bankAccountNumber?: string;
            bankDepositName?: string;
            /** Format: double */
            flowPrice?: number;
            goodsId?: string;
            goodsImage?: string;
            goodsName?: string;
            id?: string;
            /** Format: date-time */
            mdeliverTime?: string;
            memberId?: string;
            memberName?: string;
            mlogisticsCode?: string;
            mlogisticsName?: string;
            mlogisticsNo?: string;
            /** Format: int32 */
            num?: number;
            orderItemSn?: string;
            orderSn?: string;
            payOrderNo?: string;
            problemDesc?: string;
            reason?: string;
            /** Format: int32 */
            refundPoint?: number;
            /** Format: date-time */
            refundTime?: string;
            refundWay?: string;
            serviceStatus?: string;
            serviceType?: string;
            skuId?: string;
            sn?: string;
            specs?: string;
            storeId?: string;
            storeName?: string;
            tradeSn?: string;
        };
        AllowOperation: {
            cancel?: boolean;
            editConsignee?: boolean;
            editPrice?: boolean;
            fulfillNoDelivery?: boolean;
            fulfillSplit?: boolean;
            fulfillWhole?: boolean;
            pay?: boolean;
            rog?: boolean;
            ship?: boolean;
            showLogistics?: boolean;
            take?: boolean;
        };
        AppVersion: {
            content?: string;
            downloadUrl?: string;
            forceUpdate?: boolean;
            type?: string;
            version?: string;
            versionName?: string;
            /** Format: date-time */
            versionUpdateDate?: string;
        };
        AppVersionVO: {
            content?: string;
            /** Format: date-time */
            createTime?: string;
            downloadUrl?: string;
            forceUpdate?: boolean;
            id?: string;
            type?: string;
            version?: string;
            versionName?: string;
            /** Format: date-time */
            versionUpdateDate?: string;
        };
        AppointmentBuyerOrderDetailVO: {
            cancelPolicySnapshot?: string;
            codes?: components["schemas"]["AppointmentVerificationCodeVO"][];
            contactName?: string;
            contactPhone?: string;
            formAnswerJson?: string;
            goodsId?: string;
            orderSn?: string;
            orderStatus?: string;
            /** Format: int32 */
            quantity?: number;
            serviceAddressSnapshot?: string;
            serviceMode?: string;
            skuId?: string;
            /** Format: date-time */
            slotDate?: string;
            slotEndTime?: string;
            slotStartTime?: string;
            workOrderStatus?: string;
        };
        AppointmentNoShowRefundDTO: {
            reason: string;
            /** Format: double */
            refundAmount: number;
            remark?: string;
        };
        AppointmentOrderSetting: {
            /** Format: int32 */
            inStoreNoShowAutoCompleteHours?: number;
            /** Format: int32 */
            serviceStartRemindMemberHours?: number;
        };
        AppointmentPlatformRefundDTO: {
            reason: string;
            /** Format: double */
            refundAmount: number;
            refundType: string;
            remark?: string;
        };
        AppointmentVerificationCodeVO: {
            code?: string;
            id?: string;
            /** Format: int32 */
            seqNo?: number;
            staffId?: string;
            staffName?: string;
            status?: string;
            /** Format: date-time */
            verifiedTime?: string;
        };
        AppointmentWorkOrderSearchParams: {
            /** Format: date-time */
            appointmentDateEnd?: string;
            /** Format: date-time */
            appointmentDateStart?: string;
            memberId?: string;
            notConvert?: boolean;
            order?: string;
            orderSn?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            serviceMode?: string;
            serviceStatus?: string;
            sort?: string;
            storeId?: string;
            storeName?: string;
            workOrderSn?: string;
        };
        AppointmentWorkOrderVO: {
            appointmentAddress?: string;
            /** Format: date-time */
            appointmentTime?: string;
            bookerName?: string;
            bookerPhone?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            memberId?: string;
            orderSn?: string;
            remark?: string;
            serviceMode?: string;
            serviceStatus?: string;
            staffId?: string;
            staffName?: string;
            storeId?: string;
            storeName?: string;
            workOrderSn?: string;
        };
        Article: {
            categoryId: string;
            content: string;
            id?: string;
            openStatus?: boolean;
            /** Format: int32 */
            sort?: number;
            title: string;
            type?: string;
        };
        ArticleCategory: {
            articleCategoryName: string;
            id?: string;
            /** Format: int32 */
            level?: number;
            parentId?: string;
            /** Format: int32 */
            sort: number;
            type?: string;
        };
        ArticleCategoryVO: {
            articleCategoryName?: string;
            children?: components["schemas"]["ArticleCategoryVO"][];
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            id?: string;
            /** Format: int32 */
            level?: number;
            parentId?: string;
            /** Format: int32 */
            sort?: number;
            type?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        ArticleSearchParams: {
            categoryId?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            sort?: string;
            title?: string;
            type?: string;
        };
        ArticleVO: {
            articleCategoryName?: string;
            categoryId?: string;
            content?: string;
            id?: string;
            openStatus?: boolean;
            /** Format: int32 */
            sort?: number;
            title?: string;
            type?: string;
        };
        BargainActivityGoodsDTO: {
            /** Format: date-time */
            createTime?: string;
            /** Format: date-time */
            endTime?: string;
            goodsId?: string;
            goodsName?: string;
            goodsSku?: components["schemas"]["GoodsSku"];
            /** Format: double */
            highestPrice?: number;
            id?: string;
            /** Format: double */
            lowestPrice?: number;
            /** Format: double */
            originalPrice?: number;
            promotionName?: string;
            /** Format: double */
            purchasePrice?: number;
            scopeId?: string;
            scopeType?: string;
            /** Format: double */
            settlementPrice?: number;
            skuId?: string;
            /** Format: date-time */
            startTime?: string;
            /** Format: int32 */
            stock?: number;
            storeId?: string;
            storeName?: string;
            thumbnail?: string;
        };
        BargainActivityGoodsOperationDTO: {
            /** Format: date-time */
            endTime: string;
            promotionGoodsList?: components["schemas"]["BargainActivityGoodsDTO"][];
            /** Format: date-time */
            startTime: string;
        };
        BargainActivityGoodsParams: {
            /** Format: int64 */
            endTime?: number;
            goodsName?: string;
            id?: string;
            promotionStatus?: string;
            scopeType?: string;
            skuId?: string;
            /** Format: int64 */
            startTime?: number;
            storeId?: string;
        };
        BillListVO: {
            /** Format: double */
            billPrice?: number;
            billStatus?: string;
            /** Format: date-time */
            createTime?: string;
            /** Format: date-time */
            endTime?: string;
            id?: string;
            sn?: string;
            /** Format: date-time */
            startTime?: string;
            storeName?: string;
        };
        BillSearchParams: {
            billStatus?: string;
            endDate?: string;
            /** Format: date-time */
            endTime?: string;
            flowType?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            paymentName?: string;
            sn?: string;
            sort?: string;
            startDate?: string;
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
            storeName?: string;
        };
        BillVO: {
            bankAccountName?: string;
            bankAccountNumber?: string;
            bankCode?: string;
            bankName?: string;
            /** Format: double */
            bargainRefundSettlementPrice?: number;
            /** Format: double */
            bargainSettlementPrice?: number;
            /** Format: double */
            billPrice?: number;
            billStatus?: string;
            /** Format: double */
            commissionPrice?: number;
            /** Format: date-time */
            createTime?: string;
            /** Format: double */
            distributionCommission?: number;
            /** Format: double */
            distributionRefundCommission?: number;
            /** Format: date-time */
            endTime?: string;
            /** Format: double */
            giftCardRefundSubsidy?: number;
            /** Format: double */
            giftCardSubsidy?: number;
            id?: string;
            /** Format: double */
            orderPrice?: number;
            /** Format: date-time */
            payTime?: string;
            /** Format: double */
            pointRefundSettlementPrice?: number;
            /** Format: double */
            pointSettlementPrice?: number;
            /** Format: double */
            refundCommissionPrice?: number;
            /** Format: double */
            refundPrice?: number;
            /** Format: double */
            siteCouponCommission?: number;
            /** Format: double */
            siteCouponRefundCommission?: number;
            sn?: string;
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
            storeName?: string;
        };
        Brand: {
            id?: string;
            logo: string;
            name: string;
        };
        BrandPageDTO: {
            name?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            sort?: string;
        };
        BrandVO: {
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            id?: string;
            logo?: string;
            name?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        BusinessCompositionDataVO: {
            /** Format: double */
            express?: number;
            /** Format: double */
            freight?: number;
            /** Format: double */
            income?: number;
            /** Format: double */
            incomeBack?: number;
            /** Format: double */
            incomeComposition?: number;
            /** Format: double */
            online?: number;
            /** Format: double */
            pay?: number;
            /** Format: int64 */
            payNum?: number;
            /** Format: double */
            price?: number;
            /** Format: double */
            priceNum?: number;
            /** Format: double */
            refund?: number;
            /** Format: int64 */
            refundOrderNum?: number;
            /** Format: double */
            refundRate?: number;
            /** Format: double */
            storeSelf?: number;
        };
        CardKeyVO: {
            /** Format: date-time */
            allocatedTime?: string;
            cardNo?: string;
            cardSecret?: string;
            status?: string;
        };
        Category: {
            /** Format: double */
            commissionRate?: number;
            id?: string;
            image?: string;
            /** Format: int32 */
            level: number;
            name: string;
            parentId: string;
            sortOrder: number;
            supportChannel?: boolean;
        };
        CategoryParameter: {
            categoryId?: string;
            parameterId?: string;
        };
        CategorySearchParams: {
            commissionRate?: number;
            deleteFlag?: boolean;
            /** Format: int32 */
            level?: number;
            name?: string;
            parentId?: string;
            parentTitle?: string;
            sortOrder?: number;
        };
        CategoryStatisticsDataVO: {
            categoryId?: string;
            categoryName?: string;
            num?: string;
            /** Format: double */
            price?: number;
        };
        CategoryVO: {
            brandList?: components["schemas"]["Brand"][];
            children?: components["schemas"]["CategoryVO"][];
            /** Format: double */
            commissionRate?: number;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            id?: string;
            image?: string;
            /** Format: int32 */
            level?: number;
            name?: string;
            parentId?: string;
            parentTitle?: string;
            sortOrder?: number;
            supportChannel?: boolean;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        ClerkQueryDTO: {
            clerkName?: string;
            departmentId?: string;
            id?: string;
            isSuper?: boolean;
            mobile?: string;
            status?: boolean;
        };
        ClerkVO: {
            clerkName?: string;
            /** Format: date-time */
            createTime?: string;
            departmentId?: string;
            departmentTitle?: string;
            id?: string;
            isSuper?: boolean;
            memberId?: string;
            menus?: components["schemas"]["StoreMenu"][];
            mobile?: string;
            roleIds?: string;
            roles?: components["schemas"]["StoreRole"][];
            shopkeeper?: boolean;
            status?: boolean;
            storeId?: string;
        };
        Commodity: {
            auditId?: string;
            auditStatus?: string;
            goodsId?: string;
            goodsImage?: string;
            id?: string;
            /** Format: int32 */
            liveGoodsId?: number;
            name?: string;
            /** Format: double */
            price?: number;
            /** Format: double */
            price2?: number;
            /** Format: int32 */
            priceType?: number;
            skuId?: string;
            storeId?: string;
            url?: string;
        };
        CommodityVO: {
            auditId?: string;
            auditStatus?: string;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            goodsId?: string;
            goodsImage?: string;
            id?: string;
            /** Format: int32 */
            liveGoodsId?: number;
            name?: string;
            /** Format: double */
            price?: number;
            /** Format: double */
            price2?: number;
            /** Format: int32 */
            priceType?: number;
            /** Format: int32 */
            quantity?: number;
            skuId?: string;
            storeId?: string;
            storeName?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
            url?: string;
        };
        CouponActivity: {
            /** @enum {string} */
            activityScope: "ALL:全部客户,DESIGNATED：指定客户";
            activityScopeInfo?: string;
            couponActivityItems?: components["schemas"]["CouponActivityItem"][];
            /** @enum {string} */
            couponActivityType: "REGISTERED:新人赠券,INVITE_NEW：邀新赠券，AUTO_COUPON：自动赠券，SPECIFY：精确发券";
            /** @enum {string} */
            couponFrequencyEnum: " DAY:每天, WEEK:每周, MONTH:每月";
            /** Format: date-time */
            endTime: string;
            id?: string;
            memberDTOS?: components["schemas"]["Member"][];
            promotionName: string;
            promotionStatus?: string;
            scopeId?: string;
            scopeType?: string;
            /** Format: date-time */
            startTime: string;
            storeId?: string;
            storeName?: string;
        };
        CouponActivityDTO: {
            activityScope?: string;
            activityScopeInfo?: string;
            couponActivityItems?: components["schemas"]["CouponActivityItem"][];
            couponActivityType?: string;
            couponFrequencyEnum?: string;
            /** Format: date-time */
            createTime?: string;
            /** Format: date-time */
            endTime?: string;
            id?: string;
            memberDTOS?: components["schemas"]["Member"][];
            promotionName?: string;
            scopeId?: string;
            scopeType?: string;
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
            storeName?: string;
        };
        CouponActivityItem: {
            activityId?: string;
            couponId?: string;
            id?: string;
            /** Format: int32 */
            num?: number;
        };
        CouponActivityItemVO: {
            activityId?: string;
            /** Format: double */
            consumeThreshold?: number;
            /** Format: double */
            couponDiscount?: number;
            couponId?: string;
            couponName?: string;
            couponType?: string;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            id?: string;
            /** Format: int32 */
            num?: number;
            /** Format: double */
            price?: number;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        CouponActivityVO: {
            activityScope?: string;
            activityScopeInfo?: string;
            couponActivityItems?: components["schemas"]["CouponActivityItemVO"][];
            couponActivityType?: string;
            couponFrequencyEnum?: string;
            /** Format: date-time */
            createTime?: string;
            /** Format: date-time */
            endTime?: string;
            id?: string;
            promotionName?: string;
            promotionStatus?: string;
            scopeId?: string;
            scopeType?: string;
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
            storeName?: string;
        };
        CouponPackageQrCodeVO: {
            activityId?: string;
            h5Url?: string;
            miniProgramCodeBase64?: string;
            miniProgramCodeError?: string;
            qrCodeBase64?: string;
        };
        CouponSearchParams: {
            couponName?: string;
            couponType?: string;
            /** Format: int64 */
            endTime?: number;
            getType?: string;
            id?: string;
            memberId?: string;
            price?: string;
            promotionStatus?: string;
            publishNum?: string;
            receivedNum?: string;
            scopeId?: string;
            scopeType?: string;
            /** Format: int64 */
            startTime?: number;
            storeId?: string;
        };
        CouponVO: {
            /** Format: double */
            consumeThreshold?: number;
            /** Format: double */
            couponDiscount?: number;
            /** Format: int32 */
            couponLimitNum?: number;
            couponName?: string;
            couponType?: string;
            /** Format: date-time */
            createTime?: string;
            description?: string;
            /** Format: int32 */
            effectiveDays?: number;
            /** Format: date-time */
            endTime?: string;
            getType?: string;
            id?: string;
            /** Format: double */
            price?: number;
            promotionGoodsList?: components["schemas"]["PromotionGoods"][];
            promotionName?: string;
            promotionStatus?: string;
            /** Format: int32 */
            publishNum?: number;
            rangeDayType?: string;
            /** Format: int32 */
            receivedNum?: number;
            scopeId?: string;
            scopeType?: string;
            /** Format: date-time */
            startTime?: string;
            /** Format: double */
            storeCommission?: number;
            storeId?: string;
            storeName?: string;
            /** Format: int32 */
            usedNum?: number;
        };
        CustomWordsVO: {
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            /** Format: int32 */
            disabled?: number;
            id?: string;
            name?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        DamageReportItemVO: {
            /** Format: double */
            amount?: number;
            goodsId?: string;
            goodsName?: string;
            id?: string;
            /** Format: int32 */
            quantity?: number;
            reportId?: string;
            skuId?: string;
            /** Format: double */
            unitPrice?: number;
        };
        DamageReportVO: {
            /** Format: date-time */
            auditTime?: string;
            auditorId?: string;
            auditorName?: string;
            /** Format: date-time */
            createTime?: string;
            /** Format: date-time */
            damageDate?: string;
            damageReasonId?: string;
            evidence?: string;
            id?: string;
            makerId?: string;
            makerName?: string;
            remark?: string;
            sn?: string;
            status?: string;
            storeId?: string;
            /** Format: double */
            totalAmount?: number;
            /** Format: int32 */
            totalQuantity?: number;
        };
        DataTrendVO: {
            /** Format: date-time */
            date?: string;
            /** Format: int64 */
            memberNum?: number;
            /** Format: int64 */
            orderNum?: number;
            /** Format: double */
            turnover?: number;
        };
        Department: {
            id?: string;
            parentId?: string;
            /** Format: double */
            sortOrder?: number;
            title: string;
        };
        DepartmentRole: {
            departmentId?: string;
            id?: string;
            roleId?: string;
        };
        DepartmentRoleVO: {
            departmentId?: string;
            id?: string;
            roleId?: string;
        };
        DepartmentVO: {
            children?: components["schemas"]["DepartmentVO"][];
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            id?: string;
            parentId?: string;
            /** Format: double */
            sortOrder?: number;
            title?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        DepositBucketVO: {
            label?: string;
            /** Format: int64 */
            memberNum?: number;
        };
        DepositQueryVO: {
            endDate?: string;
            memberId?: string;
            memberName?: string;
            startDate?: string;
        };
        DiscountPriceItem: {
            /** Format: double */
            discountPrice?: number;
            goodsId?: string;
            promotionId?: string;
            promotionName?: string;
            /** @enum {string} */
            promotionTypeEnum?: "GROUP_BUY" | "SECKILL" | "COUPON" | "PLATFORM_COUPON" | "FULL_DISCOUNT" | "PAID_MEMBER" | "MEMBER_BENEFIT" | "POINTS_GOODS" | "BARGAIN" | "COUPON_ACTIVITY";
            skuId?: string;
        };
        Distribution: {
            /** Format: double */
            canRebate?: number;
            /** Format: double */
            commissionFrozen?: number;
            /** Format: int32 */
            distributionOrderCount?: number;
            /** Format: double */
            distributionOrderPrice?: number;
            distributionStatus: string;
            gradeId?: string;
            id?: string;
            inviteCode?: string;
            /** Format: int32 */
            inviteCount?: number;
            /** Format: date-time */
            joinTime?: string;
            memberId?: string;
            memberName?: string;
            parentDistributionId?: string;
            /** Format: double */
            rebateTotal?: number;
            validCommissionAmount?: number;
            /** Format: int32 */
            validCustomerCount?: number;
            validSalesAmount?: number;
            withdrawalFrozen?: number;
            withdrawnTotal?: number;
        };
        DistributionBehaviorDataVO: {
            distributionId?: string;
            gradeName?: string;
            memberId?: string;
            mobile?: string;
            /** Format: int64 */
            newCustomerCount?: number;
            /** Format: int64 */
            newInviteCount?: number;
            newSalesAmount?: number;
            nickname?: string;
            /** Format: int64 */
            orderInviteCount?: number;
            /** Format: int64 */
            paidCustomerCount?: number;
            /** Format: int64 */
            shareCount?: number;
            /** Format: int64 */
            shareVisitCount?: number;
            /** Format: int64 */
            shareVisitorCount?: number;
            /** Format: int64 */
            sharedGoodsCount?: number;
        };
        DistributionCashSearchParams: {
            /** @enum {string} */
            distributionCashStatus?: "APPLY,PASS,REFUSE";
            memberName?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            sn?: string;
            sort?: string;
        };
        DistributionCashVO: {
            /** Format: date-time */
            createTime?: string;
            distributionCashStatus?: string;
            distributionId?: string;
            distributionName?: string;
            id?: string;
            idNumber?: string;
            name?: string;
            /** Format: date-time */
            payTime?: string;
            /** Format: double */
            price?: number;
            settlementBankAccountName?: string;
            settlementBankAccountNum?: string;
            settlementBankBranchName?: string;
            sn?: string;
        };
        DistributionCustomerRelationDetailVO: {
            bindMode?: string;
            bindSource?: string;
            /** Format: date-time */
            bindTime?: string;
            /** Format: date-time */
            createTime?: string;
            distributionId?: string;
            distributionMobile?: string;
            distributionNickname?: string;
            /** Format: date-time */
            expireAt?: string;
            hasDeadline?: boolean;
            id?: string;
            invalidReason?: string;
            /** Format: date-time */
            invalidTime?: string;
            inviteCode?: string;
            /** Format: date-time */
            lastScanTime?: string;
            memberId?: string;
            memberMobile?: string;
            memberNickname?: string;
            /** Format: date-time */
            pendingPermanentDeadline?: string;
            /** Format: date-time */
            permanentAt?: string;
            permanentBindMode?: string;
            relationEffective?: boolean;
            relationStatus?: string;
            triggerOrderSn?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        DistributionCustomerRelationLogSearchParams: {
            changeType?: string;
            /** Format: date-time */
            endDate?: string;
            memberMobile?: string;
            memberName?: string;
            /** Format: date-time */
            startDate?: string;
        };
        DistributionCustomerRelationLogVO: {
            afterDistributionId?: string;
            afterDistributionMobile?: string;
            afterDistributionNickname?: string;
            /** Format: date-time */
            afterExpireAt?: string;
            afterRelationStatus?: string;
            afterRelationStatusLabel?: string;
            beforeDistributionId?: string;
            beforeDistributionMobile?: string;
            beforeDistributionNickname?: string;
            /** Format: date-time */
            beforeExpireAt?: string;
            beforeRelationStatus?: string;
            beforeRelationStatusLabel?: string;
            changeSummary?: string;
            changeType?: string;
            changeTypeLabel?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            memberMobile?: string;
            memberNickname?: string;
            operatorType?: string;
            operatorTypeLabel?: string;
            reason?: string;
        };
        DistributionCustomerRelationSearchParams: {
            /** Format: date-time */
            bindTimeEnd?: string;
            /** Format: date-time */
            bindTimeStart?: string;
            distributionId?: string;
            distributionMobile?: string;
            hasDeadline?: boolean;
            memberId?: string;
            memberMobile?: string;
            relationEffective?: boolean;
            relationStatus?: string;
        };
        DistributionCustomerRelationVO: {
            bindMode?: string;
            bindSource?: string;
            /** Format: date-time */
            bindTime?: string;
            distributionId?: string;
            distributionMobile?: string;
            distributionNickname?: string;
            /** Format: date-time */
            expireAt?: string;
            hasDeadline?: boolean;
            id?: string;
            invalidReason?: string;
            /** Format: date-time */
            invalidTime?: string;
            memberId?: string;
            memberMobile?: string;
            memberNickname?: string;
            relationEffective?: boolean;
            relationStatus?: string;
        };
        DistributionCustomerSetting: {
            bindMode?: string;
            permanentBindMode?: string;
            /** Format: int32 */
            permanentPaidDays?: number;
            /** Format: int32 */
            shortTermBindDays?: number;
        };
        DistributionFeaturedGoodsItemVO: {
            /** Format: double */
            commission?: number;
            goodsId?: string;
            goodsName?: string;
            id?: string;
            /** Format: double */
            price?: number;
            /** Format: int32 */
            salesCount?: number;
            skuId?: string;
            specs?: string;
            thumbnail?: string;
        };
        DistributionFeaturedGoodsSettingSaveDTO: {
            centerVisible?: boolean;
            defaultShareText?: string;
            defaultSort?: string;
            /** Format: int32 */
            displayCount?: number;
            matchRule?: string;
            showSales?: boolean;
            skuIds?: string[];
            sourceMode?: string;
        };
        DistributionFeaturedGoodsSettingVO: {
            centerVisible?: boolean;
            customGoods?: components["schemas"]["DistributionFeaturedGoodsItemVO"][];
            defaultShareText?: string;
            defaultSort?: string;
            /** Format: int32 */
            displayCount?: number;
            matchRule?: string;
            showSales?: boolean;
            skuIds?: string[];
            sourceMode?: string;
        };
        DistributionGoodsAuditDTO: {
            authRemark?: string;
            authStatus: string;
            ids: string[];
        };
        DistributionGoodsDataVO: {
            commissionAmount?: number;
            dealAmount?: number;
            goodsId?: string;
            goodsName?: string;
            /** Format: int64 */
            shareCount?: number;
            /** Format: int64 */
            shareDistributorCount?: number;
            visitConversionRate?: number;
            /** Format: int64 */
            visitVisitorCount?: number;
        };
        DistributionGoodsSearchParams: {
            authStatus?: string;
            brandId?: string;
            categoryId?: string;
            goodsId?: string;
            goodsName?: string;
            goodsType?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            sort?: string;
            sortField?: string;
            sortOrder?: string;
            storeCategoryPath?: string;
            storeName?: string;
        };
        DistributionGoodsVO: {
            authRemark?: string;
            authStatus?: string;
            brandName?: string;
            /** Format: double */
            commission?: number;
            /** Format: date-time */
            createTime?: string;
            goodsId?: string;
            goodsName?: string;
            goodsType?: string;
            id?: string;
            platformCategoryName?: string;
            /** Format: double */
            price?: number;
            /** Format: int32 */
            quantity?: number;
            skuId?: string;
            sn?: string;
            specs?: string;
            storeName?: string;
            thumbnail?: string;
        };
        DistributionGrade: {
            commissionThreshold?: number;
            enableCommissionCondition?: boolean;
            enableInviteCondition?: boolean;
            enableSalesCondition?: boolean;
            goodsCommissionRate?: number;
            gradeName?: string;
            id?: string;
            inviteCommissionRate?: number;
            /** Format: int32 */
            inviteThreshold?: number;
            salesThreshold?: number;
            /** Format: int32 */
            sortOrder?: number;
        };
        DistributionGradeHistorySearchParams: {
            distributionId?: string;
            distributionMobile?: string;
            gradeId?: string;
            memberName?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            sort?: string;
            /** Format: date-time */
            upgradeTimeEnd?: string;
            /** Format: date-time */
            upgradeTimeStart?: string;
        };
        DistributionGradeHistoryVO: {
            distributionId?: string;
            goodsCommissionRate?: number;
            gradeId?: string;
            gradeName?: string;
            id?: string;
            inviteCommissionRate?: number;
            memberMobile?: string;
            memberName?: string;
            previousGradeId?: string;
            previousGradeName?: string;
            /** Format: date-time */
            upgradeTime?: string;
        };
        DistributionGradeVO: {
            commissionThreshold?: number;
            /** Format: date-time */
            createTime?: string;
            enableCommissionCondition?: boolean;
            enableInviteCondition?: boolean;
            enableSalesCondition?: boolean;
            goodsCommissionRate?: number;
            gradeName?: string;
            id?: string;
            inviteCommissionRate?: number;
            /** Format: int32 */
            inviteThreshold?: number;
            salesThreshold?: number;
            /** Format: int32 */
            sortOrder?: number;
        };
        DistributionImportBatchVO: {
            /** Format: date-time */
            createTime?: string;
            /** Format: int32 */
            failCount?: number;
            fileName?: string;
            id?: string;
            operatorId?: string;
            operatorName?: string;
            remark?: string;
            status?: string;
            /** Format: int32 */
            successCount?: number;
            /** Format: int32 */
            totalCount?: number;
        };
        DistributionImportItemVO: {
            batchId?: string;
            /** Format: date-time */
            createTime?: string;
            distributionId?: string;
            failReason?: string;
            /** Format: int32 */
            gradeSort?: number;
            id?: string;
            inviterMobile?: string;
            inviterOpenId?: string;
            mobile?: string;
            nickname?: string;
            openId?: string;
            /** Format: int32 */
            rowNum?: number;
            status?: string;
        };
        DistributionInviteCardSetting: {
            backgroundImage?: string;
            memberInfoVisible?: boolean;
            slogan?: string;
            textColor?: string;
        };
        DistributionMemberBatchGradeDTO: {
            gradeId: string;
            ids: string[];
        };
        DistributionMemberCreateDTO: {
            gradeId: string;
            inviterMobile?: string;
            mobile: string;
            nickname: string;
        };
        DistributionMemberDetailVO: {
            applyFormItems?: components["schemas"]["DistributionRecruitApplyFormItemSnapshot"][];
            applySource?: string;
            /** Format: date-time */
            applyTime?: string;
            distributionStatus?: string;
            face?: string;
            goodsCommission?: number;
            gradeName?: string;
            id?: string;
            inviteCommission?: number;
            /** Format: int32 */
            inviteCount?: number;
            /** Format: date-time */
            joinTime?: string;
            /** Format: date-time */
            memberCreateTime?: string;
            memberId?: string;
            mobile?: string;
            nickname?: string;
            /** Format: int32 */
            orderCount?: number;
            pendingApplicationId?: string;
            promotionAmount?: number;
            selfPurchaseAmount?: number;
            /** Format: int32 */
            sex?: number;
            totalCommission?: number;
            /** Format: int32 */
            totalCustomerCount?: number;
            username?: string;
            /** Format: int32 */
            validCustomerCount?: number;
            validSalesAmount?: number;
        };
        DistributionMemberUpdateDTO: {
            gradeId?: string;
            inviterMobile?: string;
            nickname: string;
        };
        DistributionMemberVO: {
            canRebate?: number;
            commissionFrozen?: number;
            distributionStatus?: string;
            gradeId?: string;
            gradeName?: string;
            id?: string;
            inviteCode?: string;
            /** Format: int32 */
            inviteCount?: number;
            inviterDistributionId?: string;
            inviterMobile?: string;
            inviterNickname?: string;
            /** Format: date-time */
            joinTime?: string;
            memberId?: string;
            mobile?: string;
            nickname?: string;
            validCommissionAmount?: number;
            /** Format: int32 */
            validCustomerCount?: number;
            validSalesAmount?: number;
            withdrawalFrozen?: number;
            withdrawnTotal?: number;
        };
        DistributionOrderSearchParams: {
            distributionName?: string;
            distributionOrderStatus?: string;
            /** Format: date-time */
            endTime?: string;
            notConvert?: boolean;
            order?: string;
            orderSn?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            sort?: string;
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
        };
        DistributionOrderVO: {
            commissionPool?: number;
            /** Format: date-time */
            createTime?: string;
            /** Format: double */
            directCommission?: number;
            distributionId?: string;
            distributionName?: string;
            distributionOrderStatus?: string;
            goodsId?: string;
            goodsName?: string;
            id?: string;
            image?: string;
            /** Format: double */
            inviteCommission?: number;
            inviteDistributionId?: string;
            inviteDistributionName?: string;
            /** Format: double */
            inviteSellBackRebate?: number;
            memberId?: string;
            memberName?: string;
            /** Format: int32 */
            num?: number;
            orderItemSn?: string;
            orderSn?: string;
            /** Format: date-time */
            paymentTime?: string;
            performanceDistributorId?: string;
            /** Format: int32 */
            refundNum?: number;
            selfPurchase?: boolean;
            /** Format: double */
            sellBackRebate?: number;
            /** Format: date-time */
            settleCycle?: string;
            /** Format: date-time */
            settleTime?: string;
            skuId?: string;
            specs?: string;
            storeId?: string;
            storeName?: string;
        };
        DistributionOverviewV2VO: {
            todayCommissionAmount?: number;
            /** Format: int64 */
            todayNewDistributorCount?: number;
            /** Format: int64 */
            todayNewSubDistributorCount?: number;
            /** Format: int64 */
            todayPaidCustomerCount?: number;
            todaySalesAmount?: number;
            totalCommissionAmount?: number;
            /** Format: int64 */
            totalDistributorCount?: number;
            /** Format: int64 */
            totalPaidCustomerCount?: number;
            totalSalesAmount?: number;
            /** Format: int64 */
            totalShareVisitorCount?: number;
            /** Format: int64 */
            totalSubDistributorCount?: number;
        };
        DistributionOverviewVO: {
            /** Format: int64 */
            applyNum?: number;
            /** Format: double */
            cashAmount?: number;
            /** Format: double */
            distributionOrderAmount?: number;
            /** Format: int64 */
            distributionOrderNum?: number;
            /** Format: int64 */
            distributorNum?: number;
            /** Format: double */
            pendingCommission?: number;
            /** Format: double */
            settledCommission?: number;
        };
        DistributionPromotionPosterSetting: {
            backgroundImage?: string;
            memberInfoVisible?: boolean;
            slogan?: string;
            textColor?: string;
        };
        DistributionRankVO: {
            /** Format: double */
            amount?: number;
            id?: string;
            name?: string;
            /** Format: int64 */
            num?: number;
            /** Format: int32 */
            rank?: number;
        };
        DistributionRecruitApplyFormItemSnapshot: {
            fieldId?: string;
            fieldName?: string;
            fieldType?: string;
            fieldValue?: string;
        };
        DistributionRecruitFieldSetting: {
            fieldName?: string;
            fieldType?: string;
            id?: string;
            placeholder?: string;
            required?: boolean;
            /** Format: int32 */
            sortOrder?: number;
        };
        DistributionRecruitPlanGoodsItemVO: {
            goodsId?: string;
            goodsName?: string;
            /** Format: double */
            price?: number;
            simpleSpecs?: string;
            skuId?: string;
            sn?: string;
            thumbnail?: string;
        };
        DistributionRecruitSetting: {
            agreementContent?: string;
            applyMode?: string;
            auditMode?: string;
            fields?: components["schemas"]["DistributionRecruitFieldSetting"][];
            joinConditionType?: string;
            /** Format: int32 */
            minConsumeCount?: number;
            minSelfPurchaseAmount?: number;
            onlineEntryVisible?: boolean;
            /** Format: int32 */
            planVersion?: number;
            posterBackground?: string;
            posterBenefitText?: string;
            posterContact?: string;
            posterEnabled?: boolean;
            posterQrcodePosition?: string;
            posterRuleText?: string;
            posterTemplate?: string;
            posterTitle?: string;
            recruitGoods?: components["schemas"]["DistributionRecruitPlanGoodsItemVO"][];
            requireApplyInfo?: boolean;
            requireConsumeCount?: boolean;
            requirePurchaseGoods?: boolean;
            requireSelfPurchaseAmount?: boolean;
        };
        DistributionSearchParams: {
            /** @enum {string} */
            distributionStatus?: "APPLY,RETREAT,REFUSE,PASS";
            gradeId?: string;
            id?: string;
            inviterMobile?: string;
            /** Format: date-time */
            joinTimeEnd?: string;
            /** Format: date-time */
            joinTimeStart?: string;
            memberName?: string;
            mobile?: string;
            nickname?: string;
        };
        DistributionSettlementSetting: {
            selfPurchaseCommissionMode?: string;
        };
        DistributionStatisticsQueryParams: {
            distributionId?: string;
            /** Format: date-time */
            endTime?: string;
            goodsId?: string;
            keyword?: string;
            /** Format: date-time */
            startTime?: string;
        };
        DistributionVO: {
            /** Format: double */
            canRebate?: number;
            /** Format: double */
            commissionFrozen?: number;
            /** Format: int32 */
            distributionOrderCount?: number;
            /** Format: double */
            distributionOrderPrice?: number;
            distributionStatus?: string;
            gradeId?: string;
            id?: string;
            inviteCode?: string;
            /** Format: int32 */
            inviteCount?: number;
            /** Format: date-time */
            joinTime?: string;
            memberId?: string;
            memberName?: string;
            parentDistributionId?: string;
            /** Format: double */
            rebateTotal?: number;
            validCommissionAmount?: number;
            /** Format: int32 */
            validCustomerCount?: number;
            validSalesAmount?: number;
            withdrawalFrozen?: number;
            withdrawnTotal?: number;
        };
        DistributionWalletLogVO: {
            afterCanRebate?: number;
            afterCommissionFrozen?: number;
            afterWithdrawalFrozen?: number;
            afterWithdrawnTotal?: number;
            beforeCanRebate?: number;
            beforeCommissionFrozen?: number;
            beforeWithdrawalFrozen?: number;
            beforeWithdrawnTotal?: number;
            bizSn?: string;
            bizType?: string;
            changeAmount?: number;
            /** Format: date-time */
            createTime?: string;
            distributionId?: string;
            id?: string;
            operatorId?: string;
            remark?: string;
        };
        EnumValueVO: {
            description?: string;
            value?: string;
        };
        EvaluationQueryParams: {
            endTime?: string;
            goodsId?: string;
            goodsName?: string;
            /** @enum {string} */
            grade?: "GOOD" | "MODERATE" | "WORSE";
            haveImage?: string;
            id?: string;
            memberId?: string;
            memberName?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            replyStatus?: boolean;
            skuId?: string;
            sort?: string;
            startTime?: string;
            status?: string;
            storeId?: string;
            storeName?: string;
        };
        FeedbackVO: {
            context?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            images?: string;
            mobile?: string;
            type?: string;
            userName?: string;
        };
        File: {
            fileCategory?: string;
            fileDirectoryId?: string;
            fileKey?: string;
            /** Format: int64 */
            fileSize?: number;
            fileType?: string;
            id?: string;
            name?: string;
            ownerId?: string;
            ownerName?: string;
            url?: string;
            userEnums?: string;
        };
        FileDirectory: {
            directoryName?: string;
            directoryType?: string;
            id?: string;
            /** Format: int32 */
            level: number;
            ownerId?: string;
            parentId?: string;
        };
        FileDirectoryDTO: {
            children?: components["schemas"]["FileDirectory"][];
            directoryName?: string;
            directoryType?: string;
            id?: string;
            /** Format: int32 */
            level: number;
            ownerId?: string;
            parentId?: string;
        };
        FileOwnerDTO: {
            /** Format: date-time */
            convertEndDate?: string;
            /** Format: date-time */
            convertStartDate?: string;
            endDate?: string;
            fileCategory?: string;
            fileDirectoryId?: string;
            fileKey?: string;
            fileType?: string;
            name?: string;
            notConvert?: boolean;
            order?: string;
            ownerId?: string;
            ownerName?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            sort?: string;
            startDate?: string;
            userEnums?: string;
        };
        FinanceReportSearchParams: {
            endDate?: string;
            /** Format: date-time */
            endTime?: string;
            granularity?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            sort?: string;
            startDate?: string;
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
        };
        FullDiscountGiftItem: {
            goodsId?: string;
            goodsName?: string;
            goodsType?: string;
            /** Format: int32 */
            num?: number;
            /** Format: double */
            price?: number;
            simpleSpecs?: string;
            skuId?: string;
            thumbnail?: string;
        };
        FullDiscountRuleDTO: {
            /** Format: double */
            fullMinus?: number;
            /** Format: double */
            fullMoney?: number;
            /** Format: double */
            fullRate?: number;
            giftItems?: components["schemas"]["FullDiscountGiftItem"][];
        };
        FullDiscountSearchParams: {
            activityType?: string;
            couponFlag?: boolean;
            couponId?: string;
            /** Format: int64 */
            endTime?: number;
            id?: string;
            promotionName?: string;
            promotionStatus?: string;
            scopeType?: string;
            /** Format: int64 */
            startTime?: number;
            storeId?: string;
        };
        FullDiscountVO: {
            activityType?: string;
            couponFlag?: boolean;
            couponId?: string;
            /** Format: date-time */
            createTime?: string;
            description?: string;
            /** Format: date-time */
            endTime?: string;
            freeFreightFlag?: boolean;
            /** Format: double */
            fullMinus?: number;
            fullMinusFlag?: boolean;
            /** Format: double */
            fullMoney?: number;
            /** Format: double */
            fullRate?: number;
            fullRateFlag?: boolean;
            giftFlag?: boolean;
            giftId?: string;
            giftSkuId?: string;
            giftSkuName?: string;
            giftSkuThumbnail?: string;
            id?: string;
            /** Format: int32 */
            point?: number;
            pointFlag?: boolean;
            promotionGoodsList?: components["schemas"]["PromotionGoods"][];
            promotionName?: string;
            promotionStatus?: string;
            ruleList?: components["schemas"]["FullDiscountRuleDTO"][];
            rulesJson?: string;
            scopeId?: string;
            scopeType?: string;
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
            storeName?: string;
            title?: string;
        };
        GiftCardCashActivityDTO: {
            /** @enum {string} */
            cardType?: "CASH" | "PICKUP";
            faceValue?: number;
            giftCardName: string;
            /** Format: int32 */
            pickupCount?: number;
            /** @enum {string} */
            pickupMode?: "ONE" | "ALL" | "ANY";
            pickupSkuIds?: string[];
            /** Format: int32 */
            stockTotal: number;
            /** Format: date-time */
            validEndTime?: string;
            /** Format: int32 */
            validMonthsAfterActivate?: number;
            /** @enum {string} */
            validityType?: "LONG_TERM" | "FIXED_UNTIL" | "AFTER_ACTIVATE_MONTHS";
        };
        GiftCardCashActivitySearchParams: {
            activityStatus?: string;
            faceValueMax?: number;
            faceValueMin?: number;
            giftCardName?: string;
            /** Format: int32 */
            stockTotalMax?: number;
            /** Format: int32 */
            stockTotalMin?: number;
        };
        GiftCardCashActivityVO: {
            cardType?: string;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            faceValue?: number;
            giftCardName?: string;
            id?: string;
            /** Format: int32 */
            issuedCardQuantity?: number;
            /** Format: int32 */
            pickupCount?: number;
            pickupGoods?: components["schemas"]["PickupCardSkuVO"][];
            pickupMode?: string;
            pickupSkuIds?: string;
            /** Format: int32 */
            producedQuantity?: number;
            /** Format: int32 */
            remainingStock?: number;
            /** Format: int32 */
            stockTotal?: number;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
            /** Format: date-time */
            validEndTime?: string;
            /** Format: int32 */
            validMonthsAfterActivate?: number;
            validityType?: string;
        };
        GiftCardCashBatchCreateDTO: {
            batchRemark?: string;
            /** Format: int32 */
            quantity: number;
        };
        GiftCardCashCreateBatchSearchParams: {
            activityId?: string;
            batchRemark?: string;
            cardNo?: string;
            createBatchId?: string;
            /** Format: date-time */
            createTimeEnd?: string;
            /** Format: date-time */
            createTimeStart?: string;
            createUserName?: string;
            /** Format: date-time */
            expireTimeEnd?: string;
            /** Format: date-time */
            expireTimeStart?: string;
        };
        GiftCardCashCreateBatchVO: {
            activityId?: string;
            batchRemark?: string;
            cardNoRange?: string;
            createBatchId?: string;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            createUserMobile?: string;
            createUserName?: string;
            deleteFlag?: boolean;
            /** Format: date-time */
            expireTime?: string;
            faceValue?: number;
            giftCardName?: string;
            id?: string;
            /** Format: int32 */
            quantity?: number;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        GiftCardCashCredentialSearchParams: {
            activityId?: string;
            cardNo?: string;
            createBatchId?: string;
            issueBatchId?: string;
            memberMobile?: string;
            status?: string;
        };
        GiftCardCashCredentialVO: {
            activateMemberId?: string;
            /** Format: date-time */
            activateTime?: string;
            activityId?: string;
            balance?: number;
            /** Format: date-time */
            bindTime?: string;
            cardNo?: string;
            cardType?: string;
            createBatchId?: string;
            /** Format: date-time */
            createTime?: string;
            /** Format: date-time */
            expireTime?: string;
            faceValue?: number;
            id?: string;
            issueBatchId?: string;
            memberId?: string;
            memberMobile?: string;
            memberNickName?: string;
            pickupTradeSn?: string;
            status?: string;
        };
        GiftCardCashIssueBatchSearchParams: {
            activityId?: string;
            cardNo?: string;
            createBatchId?: string;
            /** Format: date-time */
            expireTimeEnd?: string;
            /** Format: date-time */
            expireTimeStart?: string;
            issueBatchId?: string;
            /** Format: date-time */
            issueTimeEnd?: string;
            /** Format: date-time */
            issueTimeStart?: string;
            issueUser?: string;
        };
        GiftCardCashIssueBatchVO: {
            activityId?: string;
            cardNoRange?: string;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            /** Format: date-time */
            expireTime?: string;
            faceValue?: number;
            giftCardName?: string;
            id?: string;
            issueBatchId?: string;
            issueUserMobile?: string;
            issueUserName?: string;
            /** Format: int32 */
            totalCards?: number;
            /** Format: int32 */
            totalRows?: number;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        GiftCardUsageRecordSearchParams: {
            activityId?: string;
            bizSn?: string;
            bizType?: string;
            cardNo?: string;
            flowType?: string;
            memberId?: string;
            memberMobile?: string;
            memberName?: string;
            orderSn?: string;
            tradeSn?: string;
            /** Format: date-time */
            transactionTimeEnd?: string;
            /** Format: date-time */
            transactionTimeStart?: string;
            transactionType?: string;
        };
        GiftCardUsageRecordVO: {
            balance?: number;
            balanceAfter?: number;
            bizSn?: string;
            bizType?: string;
            cardNo?: string;
            changeAmount?: number;
            /** Format: date-time */
            createTime?: string;
            credentialId?: string;
            deductAmount?: number;
            faceValue?: number;
            flowType?: string;
            giftCardName?: string;
            id?: string;
            memberId?: string;
            memberMobile?: string;
            memberName?: string;
            orderSn?: string;
            tradeSn?: string;
        };
        GiftECouponOrderSummaryVO: {
            cardKeyDelivered?: boolean;
            cardKeyFulfillMessage?: string;
            cardKeyFulfillStatus?: string;
            cardKeys?: components["schemas"]["CardKeyVO"][];
            goodsName?: string;
            orderSn?: string;
            orderStatus?: string;
            parentOrderSn?: string;
            skuId?: string;
        };
        GoodsComparisonReportVO: {
            /** Format: double */
            amountPercent?: number;
            goodsId?: string;
            goodsName?: string;
            /** Format: double */
            momAmount?: number;
            /** Format: double */
            momDiff?: number;
            momRate?: string;
            reportTime?: string;
            /** Format: double */
            salesAmount?: number;
            /** Format: int64 */
            salesNum?: number;
            /** Format: double */
            salesNumPercent?: number;
            storeId?: string;
            storeName?: string;
            /** Format: double */
            totalSalesAmount?: number;
            /** Format: double */
            yoyAmount?: number;
            /** Format: double */
            yoyDiff?: number;
            yoyRate?: string;
        };
        GoodsGroup: {
            description?: string;
            groupName: string;
            id?: string;
        };
        GoodsGroupVO: {
            /** Format: date-time */
            createTime?: string;
            description?: string;
            groupName?: string;
            id?: string;
        };
        GoodsNumVO: {
            /** Format: int32 */
            auditGoodsNum?: number;
            /** Format: int32 */
            downGoodsNum?: number;
            /** Format: int32 */
            refuseGoodsNum?: number;
            /** Format: int32 */
            upperGoodsNum?: number;
        };
        GoodsOverviewVO: {
            discountAmount?: components["schemas"]["OverViewMetricVO"];
            netSalesAmount?: components["schemas"]["OverViewMetricVO"];
            netSalesNum?: components["schemas"]["OverViewMetricVO"];
            refundAmount?: components["schemas"]["OverViewMetricVO"];
            refundNum?: components["schemas"]["OverViewMetricVO"];
            salePriceAmount?: components["schemas"]["OverViewMetricVO"];
            salesAmount?: components["schemas"]["OverViewMetricVO"];
            salesNum?: components["schemas"]["OverViewMetricVO"];
        };
        GoodsParamsDTO: {
            categoryParameterList?: components["schemas"]["CategoryParameter"][];
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            id?: string;
            /** Format: int32 */
            isIndex?: number;
            options?: string;
            paramName?: string;
            /** Format: int32 */
            required?: number;
            /** Format: int32 */
            sort?: number;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        GoodsParamsItemDTO: {
            /** Format: int32 */
            isIndex?: number;
            paramId?: string;
            paramName?: string;
            paramValue?: string;
            /** Format: int32 */
            required?: number;
            /** Format: int32 */
            sort?: number;
        };
        GoodsParamsSearchDTO: {
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            paramName: string;
            sort?: string;
        };
        GoodsParamsVO: {
            categoryParameterList?: components["schemas"]["CategoryParameter"][];
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            groupId?: string;
            id?: string;
            /** Format: int32 */
            isIndex?: number;
            optionList?: string[];
            options?: string;
            paramName?: string;
            /** Format: int32 */
            paramType?: number;
            /** Format: int32 */
            required?: number;
            /** Format: int32 */
            sort?: number;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        GoodsRankVO: {
            /** Format: double */
            amount?: number;
            /** Format: int32 */
            rank?: number;
            skuId?: string;
            skuName?: string;
        };
        GoodsRule: {
            discount?: number;
            skuId?: string;
        };
        GoodsSalesSummaryReportVO: {
            /** Format: double */
            avgPrice?: number;
            /** Format: double */
            discountAmount?: number;
            goodsId?: string;
            goodsName?: string;
            /** Format: double */
            netAmount?: number;
            /** Format: double */
            netAmountPercent?: number;
            /** Format: int64 */
            netNum?: number;
            /** Format: double */
            refundAmount?: number;
            /** Format: int64 */
            refundNum?: number;
            /** Format: double */
            salePriceAmount?: number;
            /** Format: double */
            salesAmount?: number;
            /** Format: int64 */
            salesNum?: number;
        };
        GoodsSearchParams: {
            alertQuantity?: boolean;
            authFlag?: string;
            brandId?: string;
            categoryPath?: string;
            endDate?: string;
            /** Format: int32 */
            geBuyCount?: number;
            /** Format: int32 */
            geQuantity?: number;
            goodsId?: string;
            goodsName?: string;
            goodsStatus?: string;
            goodsType?: string;
            groupId?: string;
            id?: string;
            ids?: string[];
            /** Format: int32 */
            leBuyCount?: number;
            /** Format: int32 */
            leQuantity?: number;
            marketEnable?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            price?: string;
            recommend?: boolean;
            salesModel: string;
            selfOperated?: boolean;
            simpleSpecs?: string;
            skuId?: string;
            skuIds?: string[];
            skuName?: string;
            skuSn?: string;
            sn?: string;
            sort?: string;
            startDate?: string;
            storeCategoryPath?: string;
            storeId?: string;
            storeName?: string;
            virtualSalesSet?: boolean;
        };
        GoodsSku: {
            /** Format: int32 */
            alertQuantity?: number;
            authFlag?: string;
            authMessage?: string;
            big?: string;
            brandId?: string;
            /** Format: int32 */
            buyCount?: number;
            categoryPath?: string;
            /** Format: int32 */
            commentNum?: number;
            /** Format: double */
            cost?: number;
            freightTemplateId?: string;
            goodsId?: string;
            goodsName?: string;
            goodsType: string;
            goodsUnit?: string;
            goodsVideo?: string;
            /** Format: double */
            grade?: number;
            id?: string;
            intro?: string;
            marketEnable?: string;
            mobileIntro?: string;
            original?: string;
            /** Format: double */
            price?: number;
            promotionFlag?: boolean;
            /** Format: double */
            promotionPrice?: number;
            /** Format: int32 */
            quantity?: number;
            recommend: boolean;
            /** @enum {string} */
            salesModel?: "RETAIL";
            selfOperated?: boolean;
            sellingPoint?: string;
            simpleSpecs?: string;
            small?: string;
            sn?: string;
            storeCategoryPath?: string;
            storeId?: string;
            storeName?: string;
            templateId?: string;
            thumbnail?: string;
            underMessage?: string;
            /** Format: int32 */
            viewCount?: number;
            /** Format: int32 */
            virtualSales?: number;
            /** Format: double */
            weight?: number;
        };
        GoodsSkuBriefVO: {
            goodsId?: string;
            goodsName?: string;
            goodsType?: string;
            id?: string;
            intro?: string;
            marketEnable?: string;
            /** Format: double */
            price?: number;
            promotionFlag?: boolean;
            /** Format: double */
            promotionPrice?: number;
            /** Format: int32 */
            quantity?: number;
            sellingPoint?: string;
            simpleSpecs?: string;
            sn?: string;
            specs?: string;
            storeId?: string;
            thumbnail?: string;
            /** Format: double */
            weight?: number;
        };
        GoodsSkuVO: {
            /** Format: int32 */
            alertQuantity?: number;
            authFlag?: string;
            authMessage?: string;
            big?: string;
            brandId?: string;
            /** Format: int32 */
            buyCount?: number;
            categoryPath?: string;
            /** Format: int32 */
            commentNum?: number;
            /** Format: double */
            cost?: number;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            freightTemplateId?: string;
            goodsGalleryList?: string[];
            goodsId?: string;
            goodsName?: string;
            goodsType?: string;
            goodsUnit?: string;
            goodsVideo?: string;
            /** Format: double */
            grade?: number;
            id?: string;
            intro?: string;
            marketEnable?: string;
            mobileIntro?: string;
            original?: string;
            /** Format: double */
            price?: number;
            promotionFlag?: boolean;
            /** Format: double */
            promotionPrice?: number;
            /** Format: int32 */
            quantity?: number;
            recommend?: boolean;
            salesModel?: string;
            selfOperated?: boolean;
            sellingPoint?: string;
            simpleSpecs?: string;
            slotCapacities?: {
                [key: string]: unknown;
            }[];
            small?: string;
            sn?: string;
            specList?: components["schemas"]["SpecValueVO"][];
            specs?: string;
            storeCategoryPath?: string;
            storeId?: string;
            storeName?: string;
            templateId?: string;
            thumbnail?: string;
            underMessage?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
            /** Format: int32 */
            viewCount?: number;
            /** Format: int32 */
            virtualSales?: number;
            /** Format: double */
            weight?: number;
        };
        GoodsStatisticsDataVO: {
            goodsId?: string;
            goodsName?: string;
            num?: string;
            /** Format: int64 */
            orderNum?: number;
            /** Format: double */
            price?: number;
        };
        GoodsStatisticsQueryParam: {
            /** Format: date-time */
            endTime?: string;
            /** Format: int32 */
            month?: number;
            /** @enum {string} */
            searchType?: "TODAY, YESTERDAY, LAST_SEVEN, LAST_THIRTY";
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
            timeType?: string;
            type?: string;
            /** Format: int32 */
            year?: number;
        };
        GoodsUnit: {
            id?: string;
            name: string;
        };
        GoodsUnitVO: {
            /** Format: date-time */
            createTime?: string;
            id?: string;
            name?: string;
        };
        GoodsVO: {
            appointmentSettings?: {
                [key: string]: unknown;
            };
            appointmentSlotTemplate?: {
                [key: string]: unknown;
            };
            authFlag?: string;
            authMessage?: string;
            brandId?: string;
            /** Format: int32 */
            buyCount?: number;
            categoryName?: string[];
            categoryPath?: string;
            /** Format: int32 */
            commentNum?: number;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            goodsGalleryList?: string[];
            goodsName?: string;
            goodsParamsDTOList?: components["schemas"]["GoodsParamsItemDTO"][];
            goodsType?: string;
            goodsUnit?: string;
            goodsVideo?: string;
            /** Format: double */
            grade?: number;
            id?: string;
            intro?: string;
            marketEnable?: string;
            mobileIntro?: string;
            original?: string;
            params?: string;
            /** Format: double */
            price?: number;
            /** Format: int32 */
            quantity?: number;
            recommend?: boolean;
            salesModel?: string;
            scheduledDownReason?: string;
            /** Format: date-time */
            scheduledDownTime?: string;
            scheduledUpperReason?: string;
            /** Format: date-time */
            scheduledUpperTime?: string;
            selfOperated?: boolean;
            sellingPoint?: string;
            skuList?: components["schemas"]["GoodsSkuVO"][];
            small?: string;
            spuSn?: string;
            storeCategoryPath?: string;
            storeId?: string;
            storeName?: string;
            templateId?: string;
            thumbnail?: string;
            underMessage?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        GoodsVirtualSalesDTO: {
            skuIds: string[];
            /** Format: int32 */
            virtualSales: number;
        };
        GroupBuySearchParams: {
            /** Format: int64 */
            endTime?: number;
            id?: string;
            promotionName: string;
            promotionStatus?: string;
            scopeType?: string;
            /** Format: int64 */
            startTime?: number;
            storeId?: string;
            storeName?: string;
        };
        GroupBuyVO: {
            /** Format: date-time */
            createTime?: string;
            /** Format: date-time */
            endTime?: string;
            fictitious?: boolean;
            groupBuyRule?: string;
            id?: string;
            /** Format: int32 */
            limitNum?: number;
            promotionGoodsList?: components["schemas"]["PromotionGoods"][];
            promotionName?: string;
            promotionStatus?: string;
            /** Format: int32 */
            requiredNum?: number;
            scopeId?: string;
            scopeType?: string;
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
            storeName?: string;
        };
        HistorySearchParams: {
            /** Format: date-time */
            date: string;
        };
        HotWordsDTO: {
            keywords: string;
            /** Format: int32 */
            point: number;
        };
        HotWordsSearchParams: {
            /** Format: date-time */
            endTime?: string;
            keywords: string;
            /** Format: int32 */
            month?: number;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            /** @enum {string} */
            searchType?: "TODAY, YESTERDAY, LAST_SEVEN, LAST_THIRTY";
            sort?: string;
            /** Format: date-time */
            startTIme?: string;
            timeType?: string;
            /** Format: int32 */
            top?: number;
            /** Format: int32 */
            year?: number;
        };
        IPageAdminUserVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["AdminUserVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageAfterSaleReasonVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["AfterSaleReasonVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageAfterSaleVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["AfterSaleVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageAppVersionVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["AppVersionVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageAppointmentWorkOrderVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["AppointmentWorkOrderVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageArticleVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["ArticleVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageBargainActivityGoodsDTO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["BargainActivityGoodsDTO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageBillListVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["BillListVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageBrandVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["BrandVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageClerkVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["ClerkVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageCommodityVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["CommodityVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageCouponActivityVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["CouponActivityVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageCouponVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["CouponVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageCustomWordsVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["CustomWordsVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageDamageReportVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["DamageReportVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageDistributionBehaviorDataVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["DistributionBehaviorDataVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageDistributionCashVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["DistributionCashVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageDistributionCustomerRelationLogVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["DistributionCustomerRelationLogVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageDistributionCustomerRelationVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["DistributionCustomerRelationVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageDistributionGoodsDataVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["DistributionGoodsDataVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageDistributionGoodsVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["DistributionGoodsVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageDistributionGradeHistoryVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["DistributionGradeHistoryVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageDistributionImportBatchVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["DistributionImportBatchVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageDistributionImportItemVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["DistributionImportItemVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageDistributionMemberVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["DistributionMemberVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageDistributionOrderVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["DistributionOrderVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageDistributionVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["DistributionVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageDistributionWalletLogVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["DistributionWalletLogVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageFeedbackVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["FeedbackVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageFile: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["File"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageFullDiscountVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["FullDiscountVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageGiftCardCashActivityVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["GiftCardCashActivityVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageGiftCardCashCreateBatchVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["GiftCardCashCreateBatchVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageGiftCardCashCredentialVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["GiftCardCashCredentialVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageGiftCardCashIssueBatchVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["GiftCardCashIssueBatchVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageGiftCardUsageRecordVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["GiftCardUsageRecordVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageGoodsComparisonReportVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["GoodsComparisonReportVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageGoodsGroupVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["GoodsGroupVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageGoodsParamsVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["GoodsParamsVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageGoodsSalesSummaryReportVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["GoodsSalesSummaryReportVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageGoodsSkuVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["GoodsSkuVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageGoodsUnitVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["GoodsUnitVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageGoodsVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["GoodsVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageGroupBuyVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["GroupBuyVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageInventoryCountItemVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["InventoryCountItemVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageInventoryCountVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["InventoryCountVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageLiveBlockVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["LiveBlockVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageLiveMessageVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["LiveMessageVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageLiveRoomVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["LiveRoomVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageLiveUserVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["LiveUserVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageLogisticsVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["LogisticsVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberAddressVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberAddressVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberBenefitGrantRecordVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberBenefitGrantRecordVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberBenefitVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberBenefitVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberCouponVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberCouponVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberEvaluationListVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberEvaluationListVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberExperienceLogVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberExperienceLogVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberGroupUserVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberGroupUserVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberGroupVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberGroupVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberMessageVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberMessageVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberNoticeLogVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberNoticeLogVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberNoticeSenterVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberNoticeSenterVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberNoticeVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberNoticeVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberPointsHistoryVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberPointsHistoryVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberShareBuyLogVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberShareBuyLogVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberShareLogVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberShareLogVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMemberWithdrawApplyVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberWithdrawApplyVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMessageItemVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MessageItemVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageMessageTemplateAggregateDTO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MessageTemplateAggregateDTO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageNoticeMessageVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["NoticeMessageVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageObject: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: unknown[];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageOrderComplaintVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["OrderComplaintVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageOrderLogVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["OrderLogVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageOrderReceiptDTO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["OrderReceiptDTO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageOrderSimpleVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["OrderSimpleVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPagePageDataListVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["PageDataListVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPagePaymentLog: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["PaymentLog"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPagePointsGoodsCategoryVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["PointsGoodsCategoryVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPagePointsGoodsVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["PointsGoodsVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageProcurementInboundVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["ProcurementInboundVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageProcurementOrderVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["ProcurementOrderVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPagePromotionGoodsDTO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["PromotionGoodsDTO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageRechargeVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["RechargeVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageRefundLog: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["RefundLog"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageRefundOrderStatisticsDataVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["RefundOrderStatisticsDataVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageRoleVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["RoleVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageSalesOrderDetailReportVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["SalesOrderDetailReportVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageSeckillApplyVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["SeckillApplyVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageSeckillVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["SeckillVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageSensitiveWordsVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["SensitiveWordsVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageServiceNoticeVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["ServiceNoticeVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageSpecificationVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["SpecificationVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageStockReasonVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["StockReasonVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageStoreFlowVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["StoreFlowVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageStoreMessageVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["StoreMessageVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageStorePerformanceReportVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["StorePerformanceReportVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageStoreVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["StoreVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageStudioVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["StudioVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageVerificationSourceVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["VerificationSourceVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageWalletLogVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["WalletLogVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageWechatMPMessageVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["WechatMPMessageVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageWechatMessageVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["WechatMessageVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageWechatOrderSyncLogVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["WechatOrderSyncLogVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageWechatOrderVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["WechatOrderVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageWxChannelCategoryVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["WxChannelCategoryVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageWxChannelGoodsVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["WxChannelGoodsVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageWxChannelOrderVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["WxChannelOrderVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageWxChannelRefundVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["WxChannelRefundVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        ISqlSegment: {
            sqlSegment?: string;
        };
        IndexNoticeVO: {
            /** Format: int64 */
            appointmentWorkOrder?: number;
            /** Format: int64 */
            balanceCash?: number;
            /** Format: int64 */
            complain?: number;
            /** Format: int64 */
            distributionCash?: number;
            /** Format: int64 */
            goods?: number;
            /** Format: int64 */
            refund?: number;
            /** Format: int64 */
            store?: number;
            /** Format: int64 */
            waitPayBill?: number;
        };
        IndexStatisticsVO: {
            /** Format: int64 */
            currentNumberPeopleOnline?: number;
            /** Format: int64 */
            goodsNum?: number;
            /** Format: int32 */
            lastSevenUV?: number;
            /** Format: int32 */
            lastThirtyUV?: number;
            /** Format: int64 */
            memberNum?: number;
            /** Format: int64 */
            orderNum?: number;
            /** Format: int64 */
            storeNum?: number;
            /** Format: int64 */
            todayGoodsNum?: number;
            /** Format: int64 */
            todayMemberEvaluation?: number;
            /** Format: int64 */
            todayMemberNum?: number;
            /** Format: int64 */
            todayOrderNum?: number;
            /** Format: double */
            todayOrderPrice?: number;
            /** Format: int64 */
            todayStoreNum?: number;
            /** Format: int32 */
            todayUV?: number;
            /** Format: int32 */
            yesterdayUV?: number;
        };
        InventoryCountItemVO: {
            countId?: string;
            goodsId?: string;
            goodsName?: string;
            id?: string;
            marketEnable?: string;
            /** Format: int32 */
            quantity?: number;
            skuId?: string;
            skuName?: string;
        };
        InventoryCountVO: {
            /** Format: date-time */
            countTime?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            /** Format: int32 */
            itemTotal?: number;
            makerId?: string;
            makerName?: string;
            sn?: string;
            storeId?: string;
        };
        LambdaQueryWrapperLiveUser: {
            customSqlSegment?: string;
            emptyOfEntity?: boolean;
            emptyOfNormal?: boolean;
            emptyOfWhere?: boolean;
            entity?: components["schemas"]["LiveUser"];
            expression?: components["schemas"]["MergeSegments"];
            nonEmptyOfEntity?: boolean;
            nonEmptyOfNormal?: boolean;
            nonEmptyOfWhere?: boolean;
            paramAlias?: string;
            paramNameValuePairs?: {
                [key: string]: unknown;
            };
            sqlComment?: string;
            sqlFirst?: string;
            sqlSegment?: string;
            sqlSelect?: string;
            sqlSet?: string;
            targetSql?: string;
            useAnnotationOrderBy?: boolean;
        };
        LiveBlockVO: {
            /** Format: date-time */
            createTime?: string;
            id?: string;
            liveRoomId?: string;
            reason?: string;
            storeId?: string;
            storeName?: string;
            userAvatar?: string;
            userId?: string;
            userName?: string;
        };
        LiveCoupon: {
            couponId?: string;
            couponName?: string;
            /** Format: double */
            couponPrice?: number;
            hideFlag?: boolean;
            id?: string;
            liveRoomId?: string;
            liveRoomName?: string;
            recommend?: boolean;
        };
        LiveCouponVO: {
            couponId?: string;
            couponName?: string;
            /** Format: double */
            couponPrice?: number;
            /** Format: date-time */
            createTime?: string;
            hideFlag?: boolean;
            id?: string;
            liveRoomId?: string;
            liveRoomName?: string;
            recommend?: boolean;
        };
        LiveGoods: {
            canBuyFlag?: boolean;
            goodsId?: string;
            goodsName?: string;
            hideFlag?: boolean;
            id?: string;
            liveRoomId?: string;
            /** Format: double */
            originPrice?: number;
            /** Format: int32 */
            popularity?: number;
            /** Format: double */
            price?: number;
            recommend?: boolean;
            /** Format: int32 */
            salesCount?: number;
            sellOutFlag?: boolean;
            sellPoint?: string;
            skuId?: string;
            soldOutFlag?: boolean;
            stock?: string;
            storeId?: string;
            storeName?: string;
            thumbnail?: string;
        };
        LiveGoodsVO: {
            canBuyFlag?: boolean;
            /** Format: date-time */
            createTime?: string;
            goodsId?: string;
            goodsName?: string;
            hideFlag?: boolean;
            id?: string;
            liveRoomId?: string;
            /** Format: double */
            originPrice?: number;
            /** Format: int32 */
            popularity?: number;
            /** Format: double */
            price?: number;
            recommend?: boolean;
            /** Format: int32 */
            salesCount?: number;
            sellPoint?: string;
            skuId?: string;
            soldOutFlag?: boolean;
            stock?: string;
            storeId?: string;
            storeName?: string;
            thumbnail?: string;
        };
        LiveMessage: {
            authStatus?: string;
            id?: string;
            imGroupId?: string;
            liveName?: string;
            liveRoomId?: string;
            liveUserId?: string;
            message?: string;
            userFace?: string;
            userId?: string;
            userName?: string;
        };
        LiveMessageSearchDTO: {
            liveStreamId?: string;
            liveUserId?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            queryWrapper?: components["schemas"]["QueryWrapperLiveMessage"];
            sort?: string;
            userId?: string;
        };
        LiveMessageVO: {
            authStatus?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            imGroupId?: string;
            liveName?: string;
            liveRoomId?: string;
            liveUserId?: string;
            message?: string;
            userFace?: string;
            userId?: string;
            userName?: string;
        };
        LiveOrderStatisticsVO: {
            /** Format: double */
            averageOrderValue?: number;
            /** Format: double */
            conversionRate?: number;
            /** Format: int64 */
            dealUserCount?: number;
            /** Format: int32 */
            salesVolume?: number;
            /** Format: double */
            totalAmount?: number;
        };
        LivePollingDataVO: {
            goodsList?: components["schemas"]["LiveGoods"][];
            liveCoupon?: components["schemas"]["LiveCoupon"][];
            liveCouponReceives?: components["schemas"]["MemberCoupon"][];
            liveDetail?: components["schemas"]["LiveRoom"];
        };
        LiveRoom: {
            /** Format: int64 */
            actualViewNumber?: number;
            authFlag?: boolean;
            /** Format: int32 */
            commentPeopleNumber?: number;
            coverImg?: string;
            description?: string;
            displayMode?: string;
            /** Format: date-time */
            endTime?: string;
            /** Format: int32 */
            goodsCount?: number;
            id?: string;
            imGroupId?: string;
            liveIntroduce?: string;
            liveStatus?: string;
            /** Format: int32 */
            orderCount?: number;
            pullStreamUrl?: string;
            pushStreamCode?: string;
            pushStreamServer?: string;
            sn?: string;
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
            storeName?: string;
            title?: string;
            /** Format: int32 */
            totalComments?: number;
            /** Format: int32 */
            totalLikes?: number;
            /** Format: int32 */
            viewerCount?: number;
        };
        LiveRoomSearchDTO: {
            endTime?: string;
            /** Format: int32 */
            liveId?: number;
            liveName?: string;
            liveStatus?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            queryWrapper?: components["schemas"]["QueryWrapperLiveRoom"];
            sort?: string;
            startTime?: string;
        };
        LiveRoomVO: {
            /** Format: int64 */
            actualViewNumber?: number;
            authFlag?: boolean;
            averagePrice?: number;
            /** Format: int32 */
            commentPeopleNumber?: number;
            conversionRate?: number;
            coverImg?: string;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            description?: string;
            displayMode?: string;
            /** Format: date-time */
            endTime?: string;
            /** Format: int32 */
            goodsCount?: number;
            id?: string;
            imGroupId?: string;
            imSdkAppid?: string;
            /** Format: double */
            interactionRate?: number;
            liveIntroduce?: string;
            liveStatus?: string;
            /** Format: int32 */
            orderCount?: number;
            /** Format: int32 */
            orderUserCount?: number;
            pullStreamUrl?: string;
            pushStreamCode?: string;
            pushStreamServer?: string;
            secretId?: string;
            sn?: string;
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
            storeName?: string;
            title?: string;
            totalAmount?: number;
            /** Format: int32 */
            totalComments?: number;
            /** Format: int32 */
            totalLikes?: number;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
            /** Format: int32 */
            viewerCount?: number;
        };
        LiveUser: {
            /** Format: double */
            amount?: number;
            id?: string;
            liveRoomId?: string;
            muteFlag?: boolean;
            userFace?: string;
            userId?: string;
            userName?: string;
            userSig?: string;
            watchTime?: string;
        };
        LiveUserSearchDTO: {
            liveRoomId?: string;
            muteFlag?: boolean;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            queryWrapper?: components["schemas"]["LambdaQueryWrapperLiveUser"];
            sort?: string;
            userId?: string;
        };
        LiveUserVO: {
            /** Format: double */
            amount?: number;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            liveRoomId?: string;
            muteFlag?: boolean;
            userFace?: string;
            userId?: string;
            userName?: string;
            watchTime?: string;
        };
        Logistics: {
            code: string;
            disabled?: string;
            formItems?: string;
            id?: string;
            name: string;
            standBy?: string;
        };
        LogisticsVO: {
            code?: string;
            /** Format: date-time */
            createTime?: string;
            disabled?: string;
            formItems?: string;
            id?: string;
            name?: string;
            standBy?: string;
        };
        LotteryActivity: {
            /** Format: int32 */
            dailyLimit?: number;
            description?: string;
            enabled?: boolean;
            /** Format: date-time */
            endTime?: string;
            id?: string;
            name?: string;
            prizes?: components["schemas"]["LotteryPrize"][];
            published?: boolean;
            /** Format: date-time */
            startTime?: string;
        };
        LotteryPrize: {
            activityId?: string;
            couponId?: string;
            id?: string;
            /** Format: int32 */
            issued?: number;
            name?: string;
            /** Format: int64 */
            points?: number;
            /** Format: int32 */
            sortOrder?: number;
            /** Format: int32 */
            total?: number;
            type?: string;
            /** Format: int32 */
            weight?: number;
        };
        ManagerMemberEditDTO: {
            /** Format: date-time */
            birthday?: string;
            face?: string;
            id: string;
            nickName?: string;
            password?: string;
            region?: string;
            regionId?: string;
            /** Format: int32 */
            sex: number;
        };
        MarketingOverviewVO: {
            /** Format: int64 */
            bargainActiveNum?: number;
            /** Format: int64 */
            couponActiveNum?: number;
            /** Format: int64 */
            couponPublishNum?: number;
            /** Format: int64 */
            couponReceivedNum?: number;
            /** Format: int64 */
            couponUsedNum?: number;
            /** Format: double */
            discountAmount?: number;
            /** Format: int64 */
            fullDiscountActiveNum?: number;
            /** Format: int64 */
            fullGiftActiveNum?: number;
            /** Format: int64 */
            fullMinusActiveNum?: number;
            /** Format: int64 */
            fullRateActiveNum?: number;
            /** Format: int64 */
            groupBuyActiveNum?: number;
            /** Format: int64 */
            pointsGoodsActiveNum?: number;
            /** Format: int64 */
            seckillActiveNum?: number;
        };
        Member: {
            /** Format: date-time */
            birthday?: string;
            clientEnum?: string;
            disabled?: boolean;
            /** Format: int64 */
            experience?: number;
            face?: string;
            gradeId?: string;
            haveStore?: boolean;
            id?: string;
            /** Format: date-time */
            lastLoginDate?: string;
            mobile: string;
            nickName?: string;
            password?: string;
            /** Format: int64 */
            point?: number;
            region?: string;
            regionId?: string;
            /** Format: int32 */
            sex?: number;
            storeId?: string;
            /** Format: int64 */
            totalPoint?: number;
            username?: string;
        };
        MemberAddDTO: {
            mobile: string;
            password?: string;
            username: string;
        };
        MemberAddressDTO: {
            consigneeAddressIdPath: string;
            consigneeAddressPath: string;
            consigneeDetail: string;
            consigneeMobile?: string;
            consigneeName: string;
        };
        MemberAddressSaveDTO: {
            alias?: string;
            consigneeAddressIdPath?: string;
            consigneeAddressPath?: string;
            detail?: string;
            id?: string;
            isDefault?: boolean;
            lat?: string;
            lon?: string;
            memberId?: string;
            mobile: string;
            name: string;
        };
        MemberAddressVO: {
            alias?: string;
            consigneeAddressIdPath?: string;
            consigneeAddressPath?: string;
            /** Format: date-time */
            createTime?: string;
            detail?: string;
            id?: string;
            isDefault?: boolean;
            lat?: string;
            lon?: string;
            memberId?: string;
            mobile?: string;
            name?: string;
        };
        MemberAnalysisVO: {
            /** Format: int64 */
            activeMemberNum?: number;
            /** Format: double */
            newCustomerRatio?: number;
            /** Format: double */
            oldCustomerRatio?: number;
            /** Format: double */
            repurchaseRate?: number;
        };
        MemberBenefit: {
            benefitConfig?: string;
            benefitDesc?: string;
            benefitLogo?: string;
            benefitName: string;
            /** Format: int32 */
            benefitSort: number;
            benefitState: string;
            benefitType?: string;
            id?: string;
        };
        MemberBenefitCouponItemVO: {
            /** Format: double */
            couponDiscount?: number;
            couponId?: string;
            couponName?: string;
            couponType?: string;
            faceValueText?: string;
            /** Format: double */
            price?: number;
            /** Format: int32 */
            quantity?: number;
            validityText?: string;
        };
        MemberBenefitDetailVO: {
            benefit?: components["schemas"]["MemberBenefit"];
            couponItems?: components["schemas"]["MemberBenefitCouponItemVO"][];
        };
        MemberBenefitGrantRecordVO: {
            /** Format: date-time */
            createTime?: string;
            gradeId?: string;
            gradeName?: string;
            id?: string;
            memberId?: string;
            memberMobile?: string;
            memberUsername?: string;
        };
        MemberBenefitVO: {
            benefitConfig?: string;
            benefitDesc?: string;
            benefitLogo?: string;
            benefitName?: string;
            /** Format: int32 */
            benefitSort?: number;
            benefitState?: string;
            benefitType?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
        };
        MemberCoupon: {
            /** Format: double */
            consumeThreshold?: number;
            /** Format: date-time */
            consumptionTime?: string;
            couponId?: string;
            couponType?: string;
            /** Format: double */
            discount?: number;
            /** Format: date-time */
            endTime?: string;
            getType?: string;
            id?: string;
            liveRoomId?: string;
            liveRoomName?: string;
            memberCouponStatus?: string;
            memberId?: string;
            memberName?: string;
            platformFlag?: boolean;
            /** Format: double */
            price?: number;
            scopeId?: string;
            scopeType?: string;
            /** Format: date-time */
            startTime?: string;
            /** Format: double */
            storeCommission?: number;
            storeId?: string;
            storeName?: string;
        };
        MemberCouponSearchParams: {
            /** Format: double */
            consumeThreshold?: number;
            couponId?: string;
            couponName?: string;
            couponType?: string;
            /** Format: int64 */
            endTime?: number;
            getType?: string;
            id?: string;
            liveRoomId?: string;
            memberCouponStatus?: string;
            memberId?: string;
            memberName?: string;
            price?: string;
            promotionStatus?: string;
            scopeId?: string;
            scopeType?: string;
            /** Format: int64 */
            startTime?: number;
            storeId?: string;
        };
        MemberCouponVO: {
            /** Format: double */
            consumeThreshold?: number;
            /** Format: date-time */
            consumptionTime?: string;
            couponId?: string;
            couponName?: string;
            couponType?: string;
            /** Format: date-time */
            createTime?: string;
            /** Format: double */
            discount?: number;
            /** Format: date-time */
            endTime?: string;
            getType?: string;
            id?: string;
            liveRoomId?: string;
            liveRoomName?: string;
            memberCouponStatus?: string;
            memberId?: string;
            memberName?: string;
            platformFlag?: boolean;
            /** Format: double */
            price?: number;
            reason?: string;
            scopeId?: string;
            scopeType?: string;
            /** Format: date-time */
            startTime?: string;
            /** Format: double */
            storeCommission?: number;
            storeId?: string;
            storeName?: string;
        };
        MemberDistributionVO: {
            clientEnum?: string;
            /** Format: int32 */
            num?: number;
            /** Format: double */
            proportion?: number;
        };
        MemberEvaluationListVO: {
            content?: string;
            /** Format: date-time */
            createTime?: string;
            /** Format: int32 */
            deliveryScore?: number;
            /** Format: int32 */
            descriptionScore?: number;
            goodsId?: string;
            goodsImage?: string;
            goodsName?: string;
            /** @enum {string} */
            grade?: "GOOD,NEUTRAL,BAD";
            id?: string;
            images?: string;
            memberId?: string;
            memberName?: string;
            memberProfile?: string;
            orderNo?: string;
            replyStatus?: boolean;
            /** Format: int32 */
            serviceScore?: number;
            /** @enum {string} */
            status?: " OPEN 正常 ,CLOSE 关闭";
            storeId?: string;
            storeName?: string;
            top?: boolean;
        };
        MemberEvaluationVO: {
            content?: string;
            /** Format: date-time */
            createTime?: string;
            /** Format: int32 */
            deliveryScore?: number;
            /** Format: int32 */
            descriptionScore?: number;
            evaluationImages?: string[];
            goodsId?: string;
            goodsImage?: string;
            goodsName?: string;
            grade?: string;
            haveImage?: boolean;
            haveReplyImage?: boolean;
            id?: string;
            images?: string;
            memberId?: string;
            memberName?: string;
            memberProfile?: string;
            orderItemSn?: string;
            orderNo?: string;
            reply?: string;
            replyEvaluationImages?: string[];
            replyImage?: string;
            replyStatus?: boolean;
            /** Format: int32 */
            serviceScore?: number;
            skuId?: string;
            status?: string;
            storeId?: string;
            storeName?: string;
            top?: boolean;
        };
        MemberExperienceLogVO: {
            /** Format: int64 */
            beforeExperience?: number;
            bizId?: string;
            content?: string;
            /** Format: date-time */
            createTime?: string;
            /** Format: int64 */
            experience?: number;
            id?: string;
            memberId?: string;
            memberMobile?: string;
            memberName?: string;
            ruleKey?: string;
            /** Format: int64 */
            variableExperience?: number;
        };
        MemberGenderDistributionVO: {
            /** Format: int64 */
            num?: number;
            /** Format: double */
            proportion?: number;
            /** Format: int32 */
            sex?: number;
        };
        MemberGrade: {
            benefitIds?: string;
            gradeBackground?: string;
            gradeFontColor?: string;
            gradeImage: string;
            gradeName: string;
            /** Format: int32 */
            gradeSort: number;
            gradeState: string;
            id?: string;
            isDefault?: boolean;
            /** Format: int32 */
            requiredExperience: number;
        };
        MemberGradeDetailVO: {
            benefits?: components["schemas"]["MemberBenefit"][];
            grade?: components["schemas"]["MemberGrade"];
        };
        MemberGradeVO: {
            benefitIds?: string;
            /** Format: date-time */
            createTime?: string;
            gradeBackground?: string;
            gradeFontColor?: string;
            gradeImage?: string;
            gradeName?: string;
            /** Format: int32 */
            gradeSort?: number;
            gradeState?: string;
            id?: string;
            isDefault?: boolean;
            /** Format: int32 */
            requiredExperience?: number;
        };
        MemberGroup: {
            description?: string;
            groupName: string;
            id?: string;
            /** Format: int64 */
            memberCount?: number;
        };
        MemberGroupUserVO: {
            /** Format: date-time */
            createTime?: string;
            groupId?: string;
            id?: string;
            memberId?: string;
        };
        MemberGroupVO: {
            /** Format: date-time */
            createTime?: string;
            description?: string;
            groupName?: string;
            id?: string;
            /** Format: int64 */
            memberCount?: number;
        };
        MemberMessageQueryVO: {
            memberId?: string;
            messageId?: string;
            status?: string;
            title?: string;
        };
        MemberMessageVO: {
            content?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            memberId?: string;
            memberName?: string;
            messageId?: string;
            status?: string;
            title?: string;
        };
        MemberNewTrendVO: {
            /** Format: date-time */
            date?: string;
            /** Format: int64 */
            newlyAdded?: number;
        };
        MemberNoticeLog: {
            adminId?: string;
            adminName?: string;
            content?: string;
            id?: string;
            memberIds?: string;
            /** Format: date-time */
            sendTime?: string;
            /** Format: int32 */
            sendType?: number;
            title?: string;
        };
        MemberNoticeLogVO: {
            adminId?: string;
            adminName?: string;
            content?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            memberIds?: string;
            /** Format: date-time */
            sendTime?: string;
            /** Format: int32 */
            sendType?: number;
            title?: string;
        };
        MemberNoticeSenter: {
            content?: string;
            id?: string;
            memberIds?: string;
            sendType?: string;
            title?: string;
        };
        MemberNoticeSenterVO: {
            content?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            memberIds?: string;
            sendType?: string;
            title?: string;
        };
        MemberNoticeVO: {
            content?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            isRead?: boolean;
            memberId?: string;
            /** Format: int64 */
            receiveTime?: number;
            title?: string;
        };
        MemberOverviewVO: {
            customerPrice?: components["schemas"]["OverViewMetricVO"];
            newMemberNum?: components["schemas"]["OverViewMetricVO"];
            payAmount?: components["schemas"]["OverViewMetricVO"];
            payMemberNum?: components["schemas"]["OverViewMetricVO"];
            payOrderNum?: components["schemas"]["OverViewMetricVO"];
            rechargeMemberNum?: components["schemas"]["OverViewMetricVO"];
            totalMemberNum?: components["schemas"]["OverViewMetricVO"];
        };
        MemberPointsHistoryVO: {
            /** Format: int64 */
            point?: number;
            /** Format: int64 */
            totalPoint?: number;
        };
        MemberPointsStatisticsVO: {
            /** Format: int64 */
            totalPoint?: number;
            /** Format: int64 */
            unUsedPoint?: number;
        };
        MemberRegionDistributionVO: {
            /** Format: int64 */
            num?: number;
            /** Format: double */
            proportion?: number;
            region?: string;
        };
        MemberSearchVO: {
            disabled?: string;
            gradeId?: string;
            groupId?: string;
            id?: string;
            /** Format: int64 */
            maxPoint?: number;
            /** Format: int64 */
            minPoint?: number;
            mobile?: string;
            nickName?: string;
            username?: string;
        };
        MemberShareBuyLogVO: {
            /** Format: date-time */
            createTime?: string;
            id?: string;
            inviteeId?: string;
            inviteeMobile?: string;
            inviteeName?: string;
            inviteeNickName?: string;
            inviterId?: string;
            inviterMobile?: string;
            inviterName?: string;
            inviterNickName?: string;
            /** Format: double */
            orderAmount?: number;
            orderSn?: string;
            /** Format: int64 */
            rewardExperience?: number;
            rewardStatus?: string;
        };
        MemberShareLogVO: {
            /** Format: date-time */
            createTime?: string;
            id?: string;
            memberId?: string;
            memberMobile?: string;
            memberName?: string;
            memberNickName?: string;
            relatedId?: string;
            sharePage?: string;
            shareScene?: string;
        };
        MemberStatisticsDataVO: {
            /** Format: int64 */
            activeQuantity?: number;
            /** Format: date-time */
            createDate?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            /** Format: int64 */
            memberCount?: number;
            /** Format: int64 */
            newlyAdded?: number;
        };
        MemberVO: {
            /** Format: date-time */
            birthday?: string;
            clientEnum?: string;
            disabled?: boolean;
            /** Format: int64 */
            experience?: number;
            face?: string;
            gradeId?: string;
            gradeName?: string;
            groupNames?: string;
            haveStore?: boolean;
            /** Format: date-time */
            lastLoginDate?: string;
            /** Format: double */
            memberWallet?: number;
            mobile: string;
            nickName?: string;
            openId?: string;
            /** Format: int64 */
            point?: number;
            region?: string;
            regionId?: string;
            /** Format: int32 */
            sex?: number;
            storeId?: string;
            /** Format: int64 */
            totalPoint?: number;
            username?: string;
        };
        MemberWalletVO: {
            /** Format: double */
            memberFrozenWallet?: number;
            /** Format: double */
            memberWallet?: number;
        };
        MemberWithdrawApplyQueryVO: {
            applyStatus?: string;
            endDate?: string;
            memberId?: string;
            memberName?: string;
            sn?: string;
            startDate?: string;
        };
        MemberWithdrawApplyVO: {
            /** Format: double */
            applyMoney?: number;
            applyStatus?: string;
            connectNumber?: string;
            /** Format: date-time */
            createTime?: string;
            errorMessage?: string;
            id?: string;
            inspectRemark?: string;
            /** Format: date-time */
            inspectTime?: string;
            memberId?: string;
            memberName?: string;
            outBillNo?: string;
            realName?: string;
            sn?: string;
        };
        Menu: {
            frontRoute?: string;
            id?: string;
            /** Format: int32 */
            level?: number;
            name?: string;
            parentId?: string;
            path?: string;
            permission?: string;
            /** Format: double */
            sortOrder?: number;
            title?: string;
        };
        MenuSearchParams: {
            frontRoute?: string;
            icon?: string;
            /** Format: int32 */
            level?: number;
            name?: string;
            path?: string;
            title?: string;
        };
        MenuVO: {
            children?: components["schemas"]["MenuVO"][];
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            frontRoute?: string;
            id?: string;
            /** Format: int32 */
            level?: number;
            name?: string;
            parentId?: string;
            path?: string;
            permission?: string;
            /** Format: double */
            sortOrder?: number;
            title?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        MergeSegments: {
            groupBy?: components["schemas"]["ISqlSegment"][];
            having?: components["schemas"]["ISqlSegment"][];
            normal?: components["schemas"]["ISqlSegment"][];
            orderBy?: components["schemas"]["ISqlSegment"][];
            sqlSegment?: string;
        };
        Message: {
            content?: string;
            id?: string;
            messageClient?: string;
            messageRange?: string;
            title?: string;
            userIds?: string[];
            userNames?: string[];
        };
        MessageItemVO: {
            content?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            messageClient?: string;
            messageRange?: string;
            title?: string;
            userIds?: string[];
            userNames?: string[];
        };
        MessageTemplateAggregateDTO: {
            notice?: components["schemas"]["NoticeMessage"];
            wechatMp?: components["schemas"]["WechatMPMessage"];
            wechatOa?: components["schemas"]["WechatMessage"];
        };
        MessageVO: {
            content?: string;
            title?: string;
        };
        NoticeMessage: {
            emailContent?: string;
            emailStatus?: string;
            id?: string;
            noticeContent: string;
            noticeNode: string;
            noticeStatus: string;
            noticeTitle: string;
            sceneCode?: string;
            smsContent?: string;
            smsStatus?: string;
            smsTemplateCode?: string;
            type?: string;
            variable: string;
        };
        NoticeMessageDetailDTO: {
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            emailContent?: string;
            emailStatus?: string;
            id?: string;
            noticeContent?: string;
            noticeNode?: string;
            noticeStatus?: string;
            noticeTitle?: string;
            sceneCode?: string;
            smsContent?: string;
            smsStatus?: string;
            smsTemplateCode?: string;
            type?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
            variable?: string;
            variables?: string[];
        };
        NoticeMessageVO: {
            /** Format: date-time */
            createTime?: string;
            emailContent?: string;
            emailStatus?: string;
            id?: string;
            noticeContent?: string;
            noticeNode?: string;
            noticeStatus?: string;
            noticeTitle?: string;
            sceneCode?: string;
            smsContent?: string;
            smsStatus?: string;
            smsTemplateCode?: string;
            type?: string;
            variable?: string;
        };
        OnlineMemberVO: {
            /** Format: date-time */
            date?: string;
            /** Format: int32 */
            lastNum?: number;
            /** Format: int32 */
            num?: number;
        };
        Order: {
            canReturn?: boolean;
            cancelReason?: string;
            clientType?: string;
            /** Format: date-time */
            completeTime?: string;
            consigneeAddressIdPath?: string;
            consigneeAddressPath?: string;
            consigneeDetail?: string;
            consigneeMobile?: string;
            consigneeName?: string;
            deductionMethod?: string;
            deliverStatus?: string;
            deliveryMethod?: string;
            /** Format: double */
            discountPrice?: number;
            distributionId?: string;
            /** Format: double */
            flowPrice?: number;
            /** Format: double */
            freightPrice?: number;
            /** Format: int32 */
            goodsNum?: number;
            /** Format: double */
            goodsPrice?: number;
            id?: string;
            liveRoomId?: string;
            logisticsCode?: string;
            logisticsName?: string;
            logisticsNo?: string;
            /** Format: date-time */
            logisticsTime?: string;
            memberId?: string;
            memberName?: string;
            needReceipt?: boolean;
            orderPromotionType?: string;
            orderStatus?: string;
            orderType?: string;
            parentOrderSn?: string;
            payOrderNo?: string;
            payStatus?: string;
            paymentMethod?: string;
            /** Format: date-time */
            paymentTime?: string;
            priceDetail?: string;
            priceDetailDTO?: components["schemas"]["PriceDetailDTO"];
            promotionId?: string;
            qrCode?: string;
            receivableNo?: string;
            remark?: string;
            sellerRemark?: string;
            sn?: string;
            storeAddressCenter?: string;
            storeAddressMobile?: string;
            storeAddressPath?: string;
            storeId?: string;
            storeName?: string;
            tradeSn?: string;
            /** Format: double */
            updatePrice?: number;
            usePlatformMemberCouponId?: string;
            useStoreMemberCouponIds?: string;
            verificationCode?: string;
            /** Format: double */
            weight?: number;
        };
        OrderComplaintCommunication: {
            complainId?: string;
            content?: string;
            id?: string;
            owner?: string;
            ownerId?: string;
            ownerName?: string;
        };
        OrderComplaintCommunicationVO: {
            complainId?: string;
            content?: string;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            id?: string;
            owner?: string;
            ownerId?: string;
            ownerName?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        OrderComplaintOperationParams: {
            appealContent?: string;
            arbitrationResult?: string;
            complainId?: string;
            complainStatus?: string;
            images?: string[];
        };
        OrderComplaintSearchParams: {
            memberId?: string;
            memberName?: string;
            orderSn?: string;
            status?: string;
            storeId?: string;
            storeName?: string;
        };
        OrderComplaintVO: {
            appealContent?: string;
            appealImages?: string;
            appealImagesList?: string[];
            /** Format: date-time */
            appealTime?: string;
            arbitrationResult?: string;
            complainStatus?: string;
            complainTopic?: string;
            consigneeAddressPath?: string;
            consigneeMobile?: string;
            consigneeName?: string;
            content?: string;
            /** Format: date-time */
            createTime?: string;
            /** Format: double */
            freightPrice?: number;
            goodsId?: string;
            goodsImage?: string;
            goodsName?: string;
            /** Format: double */
            goodsPrice?: number;
            id?: string;
            images?: string;
            logisticsNo?: string;
            memberId?: string;
            memberName?: string;
            /** Format: int32 */
            num?: number;
            orderComplaintCommunications?: components["schemas"]["OrderComplaintCommunication"][];
            orderComplaintImages?: string[];
            /** Format: double */
            orderPrice?: number;
            orderSn?: string;
            /** Format: date-time */
            orderTime?: string;
            skuId?: string;
            storeId?: string;
            storeName?: string;
        };
        OrderDetailVO: {
            allowOperationVO?: components["schemas"]["AllowOperation"];
            deliverStatusValue?: string;
            deliveryMethodValue?: string;
            giftECouponOrders?: components["schemas"]["GiftECouponOrderSummaryVO"][];
            order?: components["schemas"]["OrderInfoVO"];
            orderItems?: components["schemas"]["OrderItem"][];
            orderLogs?: components["schemas"]["OrderLog"][];
            orderStatusValue?: string;
            payStatusValue?: string;
            paymentMethodValue?: string;
            priceDetail?: string;
            receipt?: components["schemas"]["Receipt"];
        };
        OrderInfoVO: {
            canReturn?: boolean;
            cancelReason?: string;
            clientType?: string;
            /** Format: date-time */
            completeTime?: string;
            consigneeAddressIdPath?: string;
            consigneeAddressPath?: string;
            consigneeDetail?: string;
            consigneeMobile?: string;
            consigneeName?: string;
            /** Format: date-time */
            createTime?: string;
            deliverStatus?: string;
            deliveryMethod?: string;
            /** Format: double */
            discountPrice?: number;
            distributionId?: string;
            /** Format: double */
            flowPrice?: number;
            /** Format: double */
            freightPrice?: number;
            /** Format: int32 */
            goodsNum?: number;
            /** Format: double */
            goodsPrice?: number;
            id?: string;
            liveRoomId?: string;
            logisticsCode?: string;
            logisticsName?: string;
            logisticsNo?: string;
            /** Format: date-time */
            logisticsTime?: string;
            memberId?: string;
            memberName?: string;
            needReceipt?: boolean;
            orderPromotionType?: string;
            orderStatus?: string;
            orderType?: string;
            parentOrderSn?: string;
            payOrderNo?: string;
            payStatus?: string;
            paymentMethod?: string;
            /** Format: date-time */
            paymentTime?: string;
            pickupCardId?: string;
            priceDetail?: string;
            priceDetailDTO?: components["schemas"]["PriceDetailDTO"];
            promotionId?: string;
            qrCode?: string;
            receivableNo?: string;
            remark?: string;
            sellerRemark?: string;
            sn?: string;
            storeAddressCenter?: string;
            storeAddressMobile?: string;
            storeAddressPath?: string;
            storeId?: string;
            storeName?: string;
            tradeSn?: string;
            /** Format: double */
            updatePrice?: number;
            usePlatformMemberCouponId?: string;
            useStoreMemberCouponIds?: string;
            verificationCode?: string;
            /** Format: double */
            weight?: number;
        };
        OrderItem: {
            afterSaleStatus?: string;
            cardKeyDelivered?: boolean;
            cardKeyFulfillMessage?: string;
            cardKeyFulfillStatus?: string;
            cardKeys?: components["schemas"]["CardKeyVO"][];
            categoryId?: string;
            commentStatus?: string;
            complainId?: string;
            complainStatus?: string;
            /** Format: int32 */
            deliverNumber?: number;
            /** Format: double */
            flowPrice?: number;
            goodsId?: string;
            goodsName?: string;
            /** Format: double */
            goodsPrice?: number;
            id?: string;
            image?: string;
            isRefund?: string;
            /** Format: int32 */
            num?: number;
            orderSn?: string;
            priceDetail?: string;
            priceDetailDTO?: components["schemas"]["PriceDetailDTO"];
            promotionId?: string;
            promotionType?: string;
            /** Format: double */
            refundPrice?: number;
            /** Format: int32 */
            remainDeliverNumber?: number;
            /** Format: int32 */
            returnGoodsNumber?: number;
            skuId?: string;
            sn?: string;
            snapshotId?: string;
            specs?: string;
            /** Format: double */
            subTotal?: number;
            tradeSn?: string;
            /** Format: double */
            unitPrice?: number;
        };
        OrderItemVO: {
            /** @enum {string} */
            afterSaleStatus?: "NOT_APPLIED(未申请),ALREADY_APPLIED(已申请),EXPIRED(已失效不允许申请售后)";
            commentStatus?: string;
            complainStatus?: string;
            goodsId?: string;
            /** Format: double */
            goodsPrice?: number;
            image?: string;
            isRefund?: string;
            name?: string;
            num?: string;
            refundPrice?: string;
            skuId?: string;
            sn?: string;
            specs?: string;
        };
        OrderLog: {
            message?: string;
            operatorId?: string;
            operatorName?: string;
            operatorType?: string;
            orderSn?: string;
        };
        OrderLogVO: {
            /** Format: date-time */
            createTime?: string;
            id?: string;
            message?: string;
            operatorId?: string;
            operatorName?: string;
            operatorType?: string;
            orderSn?: string;
        };
        OrderNumVO: {
            /** Format: int32 */
            closeNum?: number;
            /** Format: int32 */
            deliveredNum?: number;
            /** Format: int32 */
            finishNum?: number;
            /** Format: int32 */
            partsDeliveredNumNum?: number;
            /** Format: int32 */
            waitCheckNum?: number;
            /** Format: int32 */
            waitDeliveryNum?: number;
            /** Format: int32 */
            waitPayNum?: number;
            /** Format: int32 */
            waitSelfPickNum?: number;
            /** Format: int32 */
            waitShipNum?: number;
        };
        OrderOverviewVO: {
            /** Format: double */
            orderAmount?: number;
            orderConversionRate?: string;
            /** Format: int64 */
            orderMemberNum?: number;
            /** Format: int64 */
            orderNum?: number;
            overallConversionRate?: string;
            /** Format: double */
            paymentAmount?: number;
            /** Format: int64 */
            paymentOrderNum?: number;
            paymentsConversionRate?: string;
            /** Format: int64 */
            paymentsNum?: number;
            /** Format: int64 */
            refundOrderNum?: number;
            /** Format: double */
            refundOrderPrice?: number;
            /** Format: int64 */
            uvNum?: number;
        };
        OrderReceiptDTO: {
            bankAccount?: string;
            bankName?: string;
            companyAddress?: string;
            companyName?: string;
            companyPhone?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            invoiceAddress?: string;
            memberId?: string;
            memberName?: string;
            orderSn?: string;
            orderStatus?: string;
            personalName?: string;
            receiptContent?: string;
            receiptDetail?: string;
            receiptEmail?: string;
            receiptPhone?: string;
            /** Format: double */
            receiptPrice?: number;
            /** Format: int32 */
            receiptStatus?: number;
            receiptTitle?: string;
            receiptType?: string;
            storeId?: string;
            storeName?: string;
            taxpayerId?: string;
        };
        OrderSearchParams: {
            buyerName?: string;
            clientType?: string;
            commentStatus?: string;
            consigneeMobile?: string;
            /** Format: date-time */
            endDate?: string;
            flowPrice?: string;
            goodsName?: string;
            /** @enum {string} */
            goodsType?: "PHYSICAL_GOODS,VIRTUAL_GOODS,E_COUPON,APPOINTMENT_GOODS";
            keywords?: string;
            liveRoomId?: string;
            memberId?: string;
            notConvert?: boolean;
            order?: string;
            orderPromotionType?: string;
            orderSn?: string;
            orderStatus?: string;
            orderStatusList?: string[];
            /** @enum {string} */
            orderType?: "NORMAL,VIRTUAL,GIFT,GROUP_BUY,POINT";
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            parentOrderSn?: string;
            payStatus?: string;
            paymentMethod?: string;
            /** Format: date-time */
            paymentTime?: string;
            promotionId?: string;
            shipName?: string;
            sort?: string;
            /** Format: date-time */
            startDate?: string;
            storeId?: string;
            storeName?: string;
            tag?: string;
        };
        OrderSimpleVO: {
            allowOperationVO?: components["schemas"]["AllowOperation"];
            clientType?: string;
            consigneeMobile?: string;
            consigneeName?: string;
            /** Format: date-time */
            createTime?: string;
            deliverStatus?: string;
            deliveryMethod?: string;
            /** Format: double */
            flowPrice?: number;
            groupIsRefund?: string;
            groupRefundPrice?: string;
            memberId?: string;
            memberName?: string;
            orderItems?: components["schemas"]["OrderItemVO"][];
            orderPromotionType?: string;
            orderStatus?: string;
            orderType?: string;
            payStatus?: string;
            paymentMethod?: string;
            /** Format: date-time */
            paymentTime?: string;
            pickupCardId?: string;
            sellerRemark?: string;
            sn?: string;
            storeId?: string;
            storeName?: string;
        };
        OrderStatisticsDataVO: {
            /** Format: date-time */
            createTime?: string;
            memberName?: string;
            orderItemSn?: string;
            /** Format: double */
            price?: number;
            storeName?: string;
        };
        OverViewDataVO: {
            discount?: components["schemas"]["OverViewMetricVO"];
            income?: components["schemas"]["OverViewMetricVO"];
            incomeNoStoreValue?: components["schemas"]["OverViewMetricVO"];
            payOrderNum?: components["schemas"]["OverViewMetricVO"];
            recharge?: components["schemas"]["OverViewMetricVO"];
            rechargeUse?: components["schemas"]["OverViewMetricVO"];
            turnover?: components["schemas"]["OverViewMetricVO"];
        };
        OverViewMetricVO: {
            /** Format: double */
            current?: number;
            /** Format: double */
            lastPeriod?: number;
            rate?: string;
            trend?: string;
        };
        PageData: {
            id?: string;
            name?: string;
            num?: string;
            /** @enum {string} */
            pageClientType?: "PC,H5,WECHAT_MP,APP";
            pageData?: string;
            /** @enum {string} */
            pageShow?: "OPEN,CLOSE";
            /** @enum {string} */
            pageType?: "INDEX,STORE,SPECIAL";
        };
        PageDataDTO: {
            num?: string;
            /** @enum {string} */
            pageClientType?: "PC,H5,WECHAT_MP,APP";
            /** @enum {string} */
            pageType?: "INDEX,STORE,SPECIAL";
        };
        PageDataDetailVO: {
            /** Format: date-time */
            createTime?: string;
            id?: string;
            name?: string;
            num?: string;
            pageClientType?: string;
            pageData?: string;
            pageShow?: string;
            pageType?: string;
        };
        PageDataListVO: {
            /** Format: date-time */
            createTime?: string;
            id?: string;
            name?: string;
            /** @enum {string} */
            pageShow?: "OPEN,CLOSE";
            /** Format: date-time */
            updateTime?: string;
        };
        PageVO: {
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            sort?: string;
        };
        PaidMemberSetting: {
            agreement?: string;
            backgroundColor?: string;
            backgroundImage?: string;
            backgroundType?: string;
            benefitIds?: string[];
            description?: string;
            discount?: number;
            discountMode?: string;
            enabled?: boolean;
            fontColor?: string;
            goodsRules?: components["schemas"]["GoodsRule"][];
            icon?: string;
            /** Format: int32 */
            months?: number;
            name?: string;
            openedBackground?: string;
            openedFontColor?: string;
            openedText?: string;
            price?: number;
            priceLabel?: string;
            recommendedSkuIds?: string[];
            storeIds?: string[];
            storeScope?: string;
            unopenedBackground?: string;
            unopenedFontColor?: string;
            unopenedText?: string;
        };
        PaymentLog: {
            clientType?: string;
            /** Format: double */
            flowPrice?: number;
            id?: string;
            memberId?: string;
            memberName?: string;
            orderType?: string;
            payOrderNo?: string;
            payStatus?: string;
            paymentMethod?: string;
            /** Format: date-time */
            paymentTime?: string;
            receivableNo?: string;
            sn?: string;
            storeId?: string;
            storeName?: string;
            tradeSn?: string;
        };
        PaymentMethodSummaryVO: {
            /** Format: double */
            payAmount?: number;
            /** Format: int64 */
            payCount?: number;
            paymentName?: string;
            period?: string;
            /** Format: double */
            refundAmount?: number;
            /** Format: int64 */
            refundCount?: number;
        };
        PaymentSuccessSetting: {
            categoryId?: string;
            /** Format: int64 */
            endTime?: number;
            excludePurchased?: boolean;
            goodsEnabled?: boolean;
            /** Format: int32 */
            goodsLimit?: number;
            goodsSort?: string;
            goodsSource?: string;
            goodsTitle?: string;
            image?: string;
            promotionEnabled?: boolean;
            skuIds?: string[];
            /** Format: int64 */
            startTime?: number;
            storeIds?: string[];
            targetId?: string;
            targetType?: string;
        };
        PaymentSupportForm: {
            clients?: ("H5" | "PC" | "WECHAT_MP" | "APP" | "UNKNOWN")[];
            payments?: ("WECHAT" | "ALIPAY" | "WALLET" | "BANK_TRANSFER" | "NOT_ACTUALLY_PAID")[];
        };
        PickupCardSkuVO: {
            available?: boolean;
            goodsName?: string;
            id?: string;
            /** Format: double */
            price?: number;
            specs?: string;
            storeName?: string;
            thumbnail?: string;
        };
        PlatformPeriodReportVO: {
            /** Format: double */
            bargainSubsidy?: number;
            /** Format: double */
            commissionIncome?: number;
            /** Format: double */
            couponSubsidy?: number;
            /** Format: double */
            distributionExpense?: number;
            /** Format: double */
            giftCardSubsidy?: number;
            /** Format: double */
            gmv?: number;
            /** Format: double */
            netGmv?: number;
            period?: string;
            /** Format: double */
            pointSubsidy?: number;
            /** Format: double */
            refundAmount?: number;
            /** Format: double */
            refundBargainSubsidy?: number;
            /** Format: double */
            refundCommission?: number;
            /** Format: double */
            refundCouponSubsidy?: number;
            /** Format: double */
            refundDistribution?: number;
            /** Format: double */
            refundGiftCardSubsidy?: number;
            /** Format: double */
            refundPointSubsidy?: number;
            /** Format: double */
            storeSettlementTotal?: number;
        };
        PlatformViewVO: {
            /** Format: date-time */
            date?: string;
            /** Format: int64 */
            pvNum?: number;
            storeId?: string;
            /** Format: int64 */
            uvNum?: number;
        };
        PointsAnalysisVO: {
            /** Format: int64 */
            availablePoint?: number;
            /** Format: int64 */
            totalIssued?: number;
            /** Format: int64 */
            usedPoint?: number;
            /** Format: double */
            usedRate?: number;
        };
        PointsDistributionVO: {
            /** Format: int64 */
            memberNum?: number;
            pointRange?: string;
            /** Format: double */
            proportion?: number;
        };
        PointsGoods: {
            /** Format: int32 */
            activeStock?: number;
            /** Format: date-time */
            endTime: string;
            goodsId?: string;
            goodsName?: string;
            id?: string;
            /** Format: double */
            originalPrice?: number;
            /** Format: int64 */
            points?: number;
            pointsGoodsCategoryId?: string;
            pointsGoodsCategoryName?: string;
            promotionName: string;
            promotionStatus?: string;
            scopeId?: string;
            scopeType?: string;
            /** Format: double */
            settlementPrice?: number;
            skuId?: string;
            /** Format: date-time */
            startTime: string;
            storeId?: string;
            storeName?: string;
            thumbnail?: string;
        };
        PointsGoodsCategoryVO: {
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            id?: string;
            /** Format: int32 */
            level?: number;
            name?: string;
            parentId?: string;
            sortOrder?: number;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        PointsGoodsSearchParams: {
            /** Format: int64 */
            endTime?: number;
            goodsName?: string;
            id?: string;
            points?: string;
            pointsGoodsCategoryId?: string;
            promotionStatus?: string;
            scopeType?: string;
            skuId?: string;
            /** Format: int64 */
            startTime?: number;
            storeId?: string;
        };
        PointsGoodsVO: {
            /** Format: int32 */
            activeStock?: number;
            /** Format: date-time */
            createTime?: string;
            goodsId?: string;
            goodsName?: string;
            goodsSku?: components["schemas"]["GoodsSkuBriefVO"];
            id?: string;
            /** Format: double */
            originalPrice?: number;
            /** Format: int64 */
            points?: number;
            pointsGoodsCategoryId?: string;
            pointsGoodsCategoryName?: string;
            /** Format: double */
            settlementPrice?: number;
            skuId?: string;
            thumbnail?: string;
        };
        PointsIdentityStatVO: {
            /** Format: int64 */
            available?: number;
            /** Format: double */
            avgAvailable?: number;
            identity?: string;
            /** Format: double */
            proportion?: number;
            /** Format: int64 */
            totalIssued?: number;
            /** Format: int64 */
            usedPoint?: number;
        };
        PointsSourceDistributionVO: {
            /** Format: int64 */
            point?: number;
            /** Format: double */
            proportion?: number;
            source?: string;
            sourceName?: string;
        };
        PriceDetailDTO: {
            /** Format: double */
            billPrice?: number;
            /** Format: double */
            couponPrice?: number;
            /** Format: double */
            discountPrice?: number;
            discountPriceDetail?: components["schemas"]["DiscountPriceItem"][];
            discountPriceItem?: components["schemas"]["DiscountPriceItem"];
            /** Format: double */
            distributionCommission?: number;
            /** Format: double */
            flowPrice?: number;
            /** Format: double */
            freightPrice?: number;
            /** Format: double */
            giftCardPrice?: number;
            /** Format: double */
            goodsPrice?: number;
            joinPromotion?: components["schemas"]["PromotionSkuVO"][];
            /** Format: double */
            originalPrice?: number;
            /** Format: double */
            paidMemberSubsidy?: number;
            /** Format: int64 */
            payPoint?: number;
            /** Format: double */
            platFormCommission?: number;
            /** Format: double */
            platFormCommissionPoint?: number;
            /** Format: double */
            settlementPrice?: number;
            /** Format: double */
            siteCouponCommission?: number;
            /** Format: double */
            siteCouponPoint?: number;
            /** Format: double */
            siteCouponPrice?: number;
            /** Format: double */
            updatePrice?: number;
        };
        ProcurementInboundItemVO: {
            /** Format: int32 */
            expectedQuantity?: number;
            goodsId?: string;
            goodsName?: string;
            id?: string;
            inboundId?: string;
            /** Format: int32 */
            inboundQuantity?: number;
            procurementOrderItemId?: string;
            skuId?: string;
        };
        ProcurementInboundSearchParams: {
            inboundSn?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            procurementOrderId?: string;
            sort?: string;
        };
        ProcurementInboundVO: {
            certificateImages?: string;
            /** Format: int32 */
            confirmedQuantity?: number;
            /** Format: date-time */
            createTime?: string;
            /** Format: int32 */
            expectedQuantity?: number;
            id?: string;
            inboundSn?: string;
            /** Format: date-time */
            inboundTime?: string;
            operatorId?: string;
            operatorName?: string;
            /** Format: int32 */
            pendingQuantity?: number;
            procurementOrderId?: string;
            storeId?: string;
            /** Format: double */
            totalCost?: number;
            /** Format: double */
            totalRetailAmount?: number;
        };
        ProcurementOrderItem: {
            /** Format: date-time */
            createTime?: string;
            goodsId?: string;
            goodsName?: string;
            procurementOrderId?: string;
            /** Format: int32 */
            quantity?: number;
            /** Format: int32 */
            receivedQuantity?: number;
            /** Format: double */
            retailPrice?: number;
            skuId?: string;
            /** Format: double */
            subtotalWithTax?: number;
            /** Format: double */
            subtotalWithoutTax?: number;
            /** Format: int32 */
            taxRate?: number;
            /** Format: double */
            unitPriceWithTax?: number;
            /** Format: double */
            unitPriceWithoutTax?: number;
        };
        ProcurementOrderSearchParams: {
            /** Format: date-time */
            endAuditTime?: string;
            /** Format: date-time */
            endCreateTime?: string;
            goodsName?: string;
            notConvert?: boolean;
            order?: string;
            orderSn?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            sort?: string;
            /** Format: date-time */
            startAuditTime?: string;
            /** Format: date-time */
            startCreateTime?: string;
            status?: string;
        };
        ProcurementOrderVO: {
            /** Format: date-time */
            auditTime?: string;
            auditorId?: string;
            auditorName?: string;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            id?: string;
            items?: components["schemas"]["ProcurementOrderItem"][];
            makerId?: string;
            makerName?: string;
            orderSn?: string;
            remark?: string;
            status?: string;
            stockReasonId?: string;
            storeId?: string;
            storeName?: string;
            /** Format: double */
            totalAmount?: number;
            /** Format: int32 */
            totalQuantity?: number;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        PromotionGoods: {
            categoryPath?: string;
            /** Format: date-time */
            endTime?: string;
            goodsId?: string;
            goodsName?: string;
            goodsType?: string;
            id?: string;
            /** Format: int32 */
            limitNum?: number;
            /** Format: int32 */
            num?: number;
            /** Format: double */
            originalPrice?: number;
            /** Format: int64 */
            points?: number;
            /** Format: double */
            price?: number;
            promotionId?: string;
            promotionType?: string;
            /** Format: int32 */
            quantity?: number;
            scopeId?: string;
            scopeType?: string;
            simpleSpecs?: string;
            skuId?: string;
            sn?: string;
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
            storeName?: string;
            thumbnail?: string;
            title?: string;
        };
        PromotionGoodsDTO: {
            categoryPath?: string;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            /** Format: date-time */
            endTime?: string;
            goodsId?: string;
            goodsImage?: string;
            goodsName?: string;
            goodsType?: string;
            id?: string;
            /** Format: int32 */
            limitNum?: number;
            /** Format: int32 */
            num?: number;
            /** Format: double */
            originalPrice?: number;
            /** Format: int64 */
            points?: number;
            /** Format: double */
            price?: number;
            promotionId?: string;
            promotionType?: string;
            /** Format: int32 */
            quantity?: number;
            scopeId?: string;
            scopeType?: string;
            simpleSpecs?: string;
            skuId?: string;
            sn?: string;
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
            storeName?: string;
            thumbnail?: string;
            title?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        PromotionSkuVO: {
            activityId?: string;
            promotionType?: string;
        };
        QueryWrapperLiveMessage: {
            customSqlSegment?: string;
            emptyOfEntity?: boolean;
            emptyOfNormal?: boolean;
            emptyOfWhere?: boolean;
            entity?: components["schemas"]["LiveMessage"];
            expression?: components["schemas"]["MergeSegments"];
            nonEmptyOfEntity?: boolean;
            nonEmptyOfNormal?: boolean;
            nonEmptyOfWhere?: boolean;
            paramAlias?: string;
            paramNameValuePairs?: {
                [key: string]: unknown;
            };
            sqlComment?: string;
            sqlFirst?: string;
            sqlSegment?: string;
            sqlSelect?: string;
            sqlSet?: string;
            targetSql?: string;
            useAnnotationOrderBy?: boolean;
        };
        QueryWrapperLiveRoom: {
            customSqlSegment?: string;
            emptyOfEntity?: boolean;
            emptyOfNormal?: boolean;
            emptyOfWhere?: boolean;
            entity?: components["schemas"]["LiveRoom"];
            expression?: components["schemas"]["MergeSegments"];
            nonEmptyOfEntity?: boolean;
            nonEmptyOfNormal?: boolean;
            nonEmptyOfWhere?: boolean;
            paramAlias?: string;
            paramNameValuePairs?: {
                [key: string]: unknown;
            };
            sqlComment?: string;
            sqlFirst?: string;
            sqlSegment?: string;
            sqlSelect?: string;
            sqlSet?: string;
            targetSql?: string;
            useAnnotationOrderBy?: boolean;
        };
        RebuildStatus: {
            failedGoodsIds?: string[];
            /** Format: date-time */
            finishedAt?: string;
            message?: string;
            /** Format: int32 */
            rebuilt?: number;
            running?: boolean;
            /** Format: int32 */
            scanned?: number;
            /** Format: date-time */
            startedAt?: string;
        };
        Receipt: {
            bankAccount?: string;
            bankName?: string;
            companyAddress?: string;
            companyName?: string;
            companyPhone?: string;
            id?: string;
            invoiceAddress?: string;
            memberId?: string;
            memberName?: string;
            orderSn?: string;
            personalName?: string;
            receiptContent?: string;
            receiptDetail?: string;
            receiptEmail?: string;
            receiptPhone?: string;
            /** Format: double */
            receiptPrice?: number;
            /** Format: int32 */
            receiptStatus?: number;
            receiptTitle?: string;
            /** @enum {string} */
            receiptType?: "电子普通发票" | "增值税专用发票";
            storeId?: string;
            storeName?: string;
            taxpayerId?: string;
        };
        ReceiptSearchParams: {
            memberId?: string;
            memberName?: string;
            orderSn?: string;
            receiptStatus?: string;
            receiptTitle?: string;
            storeId?: string;
            storeName?: string;
            taxpayerId?: string;
        };
        RechargeQueryVO: {
            endDate?: string;
            memberId?: string;
            memberName?: string;
            rechargeSn?: string;
            startDate?: string;
        };
        RechargeVO: {
            /** Format: date-time */
            createTime?: string;
            id?: string;
            memberId?: string;
            memberName?: string;
            payStatus?: string;
            /** Format: date-time */
            payTime?: string;
            paymentPluginId?: string;
            receivableNo?: string;
            /** Format: double */
            rechargeMoney?: number;
            rechargeSn?: string;
            rechargeWay?: string;
        };
        RefundLog: {
            afterSaleNo?: string;
            errorMessage?: string;
            isRefund?: boolean;
            memberId?: string;
            orderSn?: string;
            outOrderNo?: string;
            /** Format: double */
            payPrice?: number;
            paymentName?: string;
            paymentReceivableNo?: string;
            receivableNo?: string;
            refundReason?: string;
            /** Format: double */
            totalAmount?: number;
        };
        RefundOrderStatisticsDataVO: {
            /** Format: double */
            finalPrice?: number;
            memberName?: string;
            name?: string;
            refundSn?: string;
            specs?: string;
            storeName?: string;
        };
        Region: {
            adCode: string;
            center: string;
            cityCode?: string;
            id?: string;
            level: string;
            name: string;
            /** Format: int32 */
            orderNum: number;
            parentId: string;
            path: string;
        };
        RegionVO: {
            adCode?: string;
            center?: string;
            children?: components["schemas"]["RegionVO"][];
            cityCode?: string;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            id?: string;
            level?: string;
            name?: string;
            /** Format: int32 */
            orderNum?: number;
            parentId?: string;
            path?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        ResultMessageAdminUserVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AdminUserVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageAfterSaleNumVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AfterSaleNumVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageAfterSaleReasonVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AfterSaleReasonVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageAfterSaleVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AfterSaleVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageAppointmentBuyerOrderDetailVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AppointmentBuyerOrderDetailVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageAppointmentOrderSetting: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AppointmentOrderSetting"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageArticleCategoryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["ArticleCategoryVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageArticleVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["ArticleVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageBillVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["BillVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageBoolean: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: boolean;
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageBrandVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["BrandVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageBusinessCompositionDataVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["BusinessCompositionDataVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageCategoryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["CategoryVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageCouponActivityDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["CouponActivityDTO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageCouponActivityVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["CouponActivityVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageCouponPackageQrCodeVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["CouponPackageQrCodeVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageCouponVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["CouponVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageCustomWordsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["CustomWordsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDamageReportVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DamageReportVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDepartmentVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DepartmentVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionCashVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionCashVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionCustomerRelationDetailVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionCustomerRelationDetailVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionCustomerSetting: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionCustomerSetting"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionFeaturedGoodsSettingVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionFeaturedGoodsSettingVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionImportBatchVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionImportBatchVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionInviteCardSetting: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionInviteCardSetting"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionMemberDetailVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionMemberDetailVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionMemberVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionMemberVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionOrderVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionOrderVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionOverviewV2VO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionOverviewV2VO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionOverviewVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionOverviewVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionPromotionPosterSetting: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionPromotionPosterSetting"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionRecruitSetting: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionRecruitSetting"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionSettlementSetting: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionSettlementSetting"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageFeedbackVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["FeedbackVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageFile: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["File"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageFileDirectory: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["FileDirectory"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageFullDiscountVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["FullDiscountVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageGiftCardCashActivityVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GiftCardCashActivityVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageGoodsGroupVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GoodsGroupVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageGoodsNumVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GoodsNumVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageGoodsOverviewVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GoodsOverviewVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageGoodsParamsDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GoodsParamsDTO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageGoodsUnitVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GoodsUnitVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageGoodsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GoodsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageGroupBuyVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GroupBuyVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageAdminUserVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageAdminUserVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageAfterSaleReasonVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageAfterSaleReasonVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageAfterSaleVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageAfterSaleVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageAppVersionVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageAppVersionVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageAppointmentWorkOrderVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageAppointmentWorkOrderVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageArticleVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageArticleVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageBargainActivityGoodsDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageBargainActivityGoodsDTO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageBillListVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageBillListVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageBrandVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageBrandVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageClerkVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageClerkVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageCommodityVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageCommodityVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageCouponActivityVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageCouponActivityVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageCouponVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageCouponVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageCustomWordsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageCustomWordsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageDamageReportVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDamageReportVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageDistributionBehaviorDataVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDistributionBehaviorDataVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageDistributionCashVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDistributionCashVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageDistributionCustomerRelationLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDistributionCustomerRelationLogVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageDistributionCustomerRelationVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDistributionCustomerRelationVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageDistributionGoodsDataVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDistributionGoodsDataVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageDistributionGoodsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDistributionGoodsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageDistributionGradeHistoryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDistributionGradeHistoryVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageDistributionImportBatchVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDistributionImportBatchVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageDistributionImportItemVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDistributionImportItemVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageDistributionMemberVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDistributionMemberVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageDistributionOrderVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDistributionOrderVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageDistributionVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDistributionVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageDistributionWalletLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDistributionWalletLogVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageFeedbackVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageFeedbackVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageFile: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageFile"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageFullDiscountVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageFullDiscountVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageGiftCardCashActivityVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGiftCardCashActivityVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageGiftCardCashCreateBatchVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGiftCardCashCreateBatchVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageGiftCardCashCredentialVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGiftCardCashCredentialVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageGiftCardCashIssueBatchVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGiftCardCashIssueBatchVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageGiftCardUsageRecordVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGiftCardUsageRecordVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageGoodsComparisonReportVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGoodsComparisonReportVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageGoodsGroupVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGoodsGroupVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageGoodsParamsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGoodsParamsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageGoodsSalesSummaryReportVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGoodsSalesSummaryReportVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageGoodsSkuVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGoodsSkuVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageGoodsUnitVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGoodsUnitVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageGoodsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGoodsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageGroupBuyVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGroupBuyVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageInventoryCountItemVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageInventoryCountItemVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageInventoryCountVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageInventoryCountVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageLiveBlockVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageLiveBlockVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageLiveMessageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageLiveMessageVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageLiveRoomVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageLiveRoomVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageLiveUserVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageLiveUserVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageLogisticsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageLogisticsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberAddressVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberAddressVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberBenefitGrantRecordVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberBenefitGrantRecordVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberBenefitVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberBenefitVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberCouponVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberCouponVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberEvaluationListVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberEvaluationListVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberExperienceLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberExperienceLogVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberGroupUserVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberGroupUserVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberGroupVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberGroupVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberMessageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberMessageVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberNoticeLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberNoticeLogVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberNoticeSenterVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberNoticeSenterVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberNoticeVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberNoticeVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberPointsHistoryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberPointsHistoryVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberShareBuyLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberShareBuyLogVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberShareLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberShareLogVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMemberWithdrawApplyVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberWithdrawApplyVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMessageItemVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMessageItemVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageMessageTemplateAggregateDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMessageTemplateAggregateDTO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageNoticeMessageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageNoticeMessageVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageObject: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageObject"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageOrderComplaintVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageOrderComplaintVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageOrderLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageOrderLogVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageOrderReceiptDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageOrderReceiptDTO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageOrderSimpleVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageOrderSimpleVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPagePageDataListVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPagePageDataListVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPagePaymentLog: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPagePaymentLog"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPagePointsGoodsCategoryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPagePointsGoodsCategoryVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPagePointsGoodsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPagePointsGoodsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageProcurementInboundVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageProcurementInboundVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageProcurementOrderVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageProcurementOrderVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPagePromotionGoodsDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPagePromotionGoodsDTO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageRechargeVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageRechargeVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageRefundLog: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageRefundLog"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageRefundOrderStatisticsDataVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageRefundOrderStatisticsDataVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageRoleVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageRoleVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageSalesOrderDetailReportVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageSalesOrderDetailReportVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageSeckillApplyVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageSeckillApplyVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageSeckillVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageSeckillVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageSensitiveWordsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageSensitiveWordsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageServiceNoticeVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageServiceNoticeVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageSpecificationVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageSpecificationVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageStockReasonVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageStockReasonVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageStoreFlowVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageStoreFlowVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageStoreMessageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageStoreMessageVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageStorePerformanceReportVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageStorePerformanceReportVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageStoreVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageStoreVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageStudioVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageStudioVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageVerificationSourceVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageVerificationSourceVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageWalletLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageWalletLogVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageWechatMPMessageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageWechatMPMessageVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageWechatMessageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageWechatMessageVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageWechatOrderSyncLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageWechatOrderSyncLogVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageWechatOrderVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageWechatOrderVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageWxChannelCategoryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageWxChannelCategoryVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageWxChannelGoodsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageWxChannelGoodsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageWxChannelOrderVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageWxChannelOrderVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageWxChannelRefundVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageWxChannelRefundVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIndexNoticeVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IndexNoticeVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIndexStatisticsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IndexStatisticsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageInteger: {
            /** Format: int32 */
            code?: number;
            message?: string;
            /** Format: int32 */
            result?: number;
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageInventoryCountVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["InventoryCountVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListAfterSaleVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AfterSaleVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListArticleCategoryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["ArticleCategoryVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListBrandVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["BrandVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListCategoryStatisticsDataVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["CategoryStatisticsDataVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListCategoryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["CategoryVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListDamageReportItemVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DamageReportItemVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListDataTrendVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DataTrendVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListDepartmentRoleVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DepartmentRoleVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListDepartmentVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DepartmentVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListDepositBucketVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DepositBucketVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListDistributionCustomerRelationLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionCustomerRelationLogVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListDistributionGradeVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionGradeVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListDistributionRankVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionRankVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListEnumValueVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["EnumValueVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListFileDirectoryDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["FileDirectoryDTO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListGoodsRankVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GoodsRankVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListGoodsSkuVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GoodsSkuVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListGoodsStatisticsDataVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GoodsStatisticsDataVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListInventoryCountItemVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["InventoryCountItemVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListLiveCouponVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["LiveCouponVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListLiveGoodsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["LiveGoodsVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListLiveRoomVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["LiveRoomVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListMemberBenefitVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberBenefitVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListMemberDistributionVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberDistributionVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListMemberGenderDistributionVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberGenderDistributionVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListMemberGradeVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberGradeVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListMemberNewTrendVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberNewTrendVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListMemberNoticeLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberNoticeLogVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListMemberNoticeSenterVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberNoticeSenterVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListMemberRegionDistributionVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberRegionDistributionVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListMemberStatisticsDataVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberStatisticsDataVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListMenuVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MenuVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListOnlineMemberVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["OnlineMemberVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListOrderStatisticsDataVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["OrderStatisticsDataVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListPaymentMethodSummaryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["PaymentMethodSummaryVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListPlatformPeriodReportVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["PlatformPeriodReportVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListPlatformViewVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["PlatformViewVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListPointsDistributionVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["PointsDistributionVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListPointsIdentityStatVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["PointsIdentityStatVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListPointsSourceDistributionVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["PointsSourceDistributionVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListProcurementInboundItemVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["ProcurementInboundItemVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListRegionVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["RegionVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListRoleMenuVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["RoleMenuVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListSettlementLedgerVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["SettlementLedgerVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListSourceDataVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["SourceDataVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListStoreManagementCategoryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreManagementCategoryVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListStoreMenuVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreMenuVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListStoreSettlementSummaryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreSettlementSummaryVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListStoreStatisticsDataVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreStatisticsDataVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListStoreVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListTimedTaskVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["TimedTaskVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListTradeTrendVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["TradeTrendVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListWxChannelOverviewDailyVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["WxChannelOverviewDailyVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListWxChannelsCategoryDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["WxChannelsCategoryDTO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageLiveCouponVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["LiveCouponVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageLiveGoodsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["LiveGoodsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageLiveMessageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["LiveMessageVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageLiveOrderStatisticsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["LiveOrderStatisticsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageLivePollingDataVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["LivePollingDataVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageLiveRoomVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["LiveRoomVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageLogisticsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["LogisticsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageLong: {
            /** Format: int32 */
            code?: number;
            message?: string;
            /** Format: int64 */
            result?: number;
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMapStringListPromotionGoodsDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: {
                [key: string]: components["schemas"]["PromotionGoodsDTO"][];
            };
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMarketingOverviewVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MarketingOverviewVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberAddressVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberAddressVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberAnalysisVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberAnalysisVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberBenefitDetailVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberBenefitDetailVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberEvaluationVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberEvaluationVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberGradeDetailVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberGradeDetailVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberGroupVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberGroupVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberNoticeLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberNoticeLogVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberNoticeSenterVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberNoticeSenterVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberNoticeVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberNoticeVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberOverviewVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberOverviewVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberPointsHistoryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberPointsHistoryVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberPointsStatisticsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberPointsStatisticsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberWalletVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberWalletVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMenuVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MenuVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageNoticeMessageDetailDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["NoticeMessageDetailDTO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageNoticeMessageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["NoticeMessageVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageObject: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: unknown;
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageOrderComplaintCommunicationVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["OrderComplaintCommunicationVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageOrderComplaintVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["OrderComplaintVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageOrderDetailVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["OrderDetailVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageOrderInfoVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["OrderInfoVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageOrderLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["OrderLogVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageOrderNumVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["OrderNumVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageOrderOverviewVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["OrderOverviewVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageOverViewDataVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["OverViewDataVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessagePageDataDetailVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["PageDataDetailVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessagePaymentSupportForm: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["PaymentSupportForm"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessagePointsAnalysisVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["PointsAnalysisVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageProcurementInboundVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["ProcurementInboundVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageProcurementOrderVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["ProcurementOrderVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageRebuildStatus: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["RebuildStatus"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageRefundLog: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["RefundLog"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageRegionVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["RegionVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageRoleVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["RoleVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageSeckillVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["SeckillVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageSensitiveWordsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["SensitiveWordsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageServiceNoticeVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["ServiceNoticeVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageSpecificationDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["SpecificationDTO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageSpecificationVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["SpecificationVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageStockReasonVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StockReasonVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageStoreAfterSaleAddressDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreAfterSaleAddressDTO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageStoreDetailVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreDetailVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageStoreMenuVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreMenuVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageStoreVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageString: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: string;
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageStudioVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StudioVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageToken: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["Token"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageTraces: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["Traces"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageUserRoleVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["UserRoleVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageVerificationSourceVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["VerificationSourceVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageWechatMPMessageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["WechatMPMessageVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageWechatMessageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["WechatMessageVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageWxChannelCategoryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["WxChannelCategoryVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageWxChannelGoodsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["WxChannelGoodsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageWxChannelOrderVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["WxChannelOrderVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageWxChannelOverviewSummaryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["WxChannelOverviewSummaryVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageWxChannelRefundVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["WxChannelRefundVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageWxChannelsSetting: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["WxChannelsSetting"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        Role: {
            defaultRole?: boolean;
            description?: string;
            id?: string;
            name?: string;
        };
        RoleMenu: {
            id?: string;
            isSuper?: boolean;
            menuId?: string;
            roleId?: string;
        };
        RoleMenuVO: {
            id?: string;
            isSuper?: boolean;
            menuId?: string;
            roleId?: string;
        };
        RoleVO: {
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            defaultRole?: boolean;
            deleteFlag?: boolean;
            description?: string;
            id?: string;
            name?: string;
            roleMenus?: components["schemas"]["RoleMenu"][];
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        SalesOrderDetailReportVO: {
            clientType?: string;
            /** Format: double */
            discountAmount?: number;
            discountDetail?: string;
            flowType?: string;
            flowTypeName?: string;
            /** Format: int32 */
            num?: number;
            /** Format: date-time */
            occurTime?: string;
            orderRefundSn?: string;
            orderSn?: string;
            paymentDetail?: string;
            paymentName?: string;
            refundSn?: string;
            /** Format: double */
            salePriceAmount?: number;
            /** Format: double */
            siteCouponPrice?: number;
            /** Format: double */
            transactionAmount?: number;
        };
        SalesReportQueryParam: {
            brandId?: string;
            categoryId?: string;
            clientType?: string;
            /** Format: date-time */
            endTime?: string;
            goodsId?: string;
            groupByDay?: boolean;
            keyword?: string;
            memberName?: string;
            /** Format: int32 */
            month?: number;
            orderSn?: string;
            orderStatus?: string;
            payStatus?: string;
            paymentMethod?: string;
            /** Format: date-time */
            queryDate?: string;
            reportDateType?: string;
            /** @enum {string} */
            searchType?: "TODAY, YESTERDAY, LAST_SEVEN, LAST_THIRTY";
            sortType?: string;
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
            timeType?: string;
            /** Format: int32 */
            year?: number;
        };
        SearchVO: {
            /** Format: date-time */
            convertEndDate?: string;
            /** Format: date-time */
            convertStartDate?: string;
            endDate?: string;
            startDate?: string;
        };
        SeckillApply: {
            failReason?: string;
            goodsName: string;
            id?: string;
            /** Format: double */
            originalPrice?: number;
            /** Format: double */
            price: number;
            promotionApplyStatus?: string;
            /** Format: int32 */
            quantity: number;
            /** Format: int32 */
            salesNum?: number;
            seckillId: string;
            simpleSpecs?: string;
            skuId: string;
            sn?: string;
            storeId?: string;
            storeName?: string;
            thumbnail?: string;
            /** Format: int32 */
            timeLine: number;
        };
        SeckillApplyVO: {
            /** Format: date-time */
            createTime?: string;
            failReason?: string;
            goodsName?: string;
            id?: string;
            /** Format: double */
            originalPrice?: number;
            /** Format: double */
            price?: number;
            promotionApplyStatus?: string;
            /** Format: int32 */
            quantity?: number;
            /** Format: int32 */
            salesNum?: number;
            seckillId?: string;
            simpleSpecs?: string;
            skuId?: string;
            sn?: string;
            storeId?: string;
            storeName?: string;
            thumbnail?: string;
            /** Format: int32 */
            timeLine?: number;
        };
        SeckillSearchParams: {
            /** Format: int64 */
            endTime?: number;
            goodsName?: string;
            id?: string;
            promotionApplyStatus?: string;
            promotionName?: string;
            promotionStatus?: string;
            scopeType?: string;
            seckillId?: string;
            skuId?: string;
            /** Format: int64 */
            startTime?: number;
            storeId?: string;
            storeIds?: string[];
            /** Format: int32 */
            timeLine?: number;
        };
        SeckillVO: {
            /** Format: date-time */
            applyEndTime?: string;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            /** Format: date-time */
            endTime?: string;
            /** Format: int32 */
            goodsNum?: number;
            hours?: string;
            id?: string;
            promotionName?: string;
            scopeId?: string;
            scopeType?: string;
            seckillApplyList?: components["schemas"]["SeckillApply"][];
            seckillApplyStatus?: string;
            seckillRule?: string;
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
            storeIds?: string;
            storeName?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        SensitiveWords: {
            id?: string;
            sensitiveWord: string;
        };
        SensitiveWordsVO: {
            /** Format: date-time */
            createTime?: string;
            id?: string;
            sensitiveWord?: string;
        };
        ServiceNotice: {
            bannerImage?: string;
            content?: string;
            id?: string;
            storeId?: string;
            subTitle?: string;
            title?: string;
            toUrl?: string;
        };
        ServiceNoticeVO: {
            bannerImage?: string;
            content?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            storeId?: string;
            subTitle?: string;
            title?: string;
            toUrl?: string;
        };
        SettlementLedgerVO: {
            /** Format: double */
            checkUnpaidAmount?: number;
            /** Format: double */
            outUnpaidAmount?: number;
            /** Format: double */
            paidAmount?: number;
            /** Format: double */
            pendingFlowAmount?: number;
            storeId?: string;
            storeName?: string;
        };
        SourceDataVO: {
            /** Format: double */
            income?: number;
            payType?: string;
            /** Format: double */
            recharge?: number;
            /** Format: double */
            total?: number;
        };
        SpecValueVO: {
            specImage?: string[];
            specName?: string;
            /** Format: int32 */
            specType?: number;
            specValue?: string;
        };
        SpecificationDTO: {
            categoryIds?: string[];
            id?: string;
            specName: string;
            values?: string[];
        };
        SpecificationSearchDTO: {
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            sort?: string;
            specName?: string;
        };
        SpecificationVO: {
            categoryIds?: string[];
            id?: string;
            specName?: string;
            values?: string[];
        };
        StatisticsQueryParam: {
            /** Format: date-time */
            endTime?: string;
            /** Format: int32 */
            month?: number;
            /** @enum {string} */
            searchType?: "TODAY, YESTERDAY, LAST_SEVEN, LAST_THIRTY";
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
            timeType?: string;
            /** Format: int32 */
            year?: number;
        };
        StockReason: {
            category?: string;
            id?: string;
            reason?: string;
        };
        StockReasonVO: {
            category?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            reason?: string;
        };
        StoreAfterSaleAddressDTO: {
            salesConsigneeAddressId?: string;
            salesConsigneeAddressPath?: string;
            salesConsigneeDetail?: string;
            salesConsigneeMobile?: string;
            salesConsigneeName?: string;
        };
        StoreDetailVO: {
            companyAddress: string;
            companyAddressIdPath?: string;
            companyAddressPath?: string;
            companyEmail?: string;
            companyName: string;
            companyPhone?: string;
            /** Format: date-time */
            createTime?: string;
            ddCode?: string;
            /** Format: int32 */
            employeeNum?: number;
            goodsManagementCategory: string;
            legalId: string;
            legalName: string;
            legalPhoto: string;
            licencePhoto: string;
            licenseNum?: string;
            linkName: string;
            linkPhone: string;
            memberName?: string;
            /** Format: double */
            registeredCapital?: number;
            salesConsigneeAddressId?: string;
            salesConsigneeAddressPath?: string;
            salesConsigneeDetail?: string;
            salesConsigneeMobile?: string;
            salesConsigneeName?: string;
            scope?: string;
            selfOperated: boolean;
            settlementBankAccountName: string;
            settlementBankAccountNum: string;
            settlementBankBranchName: string;
            settlementBankJointName: string;
            settlementCycle?: string;
            storeAddressDetail?: string;
            storeAddressIdPath?: string;
            storeAddressPath?: string;
            storeCenter?: string;
            storeDesc: string;
            storeDisable?: string;
            storeId: string;
            storeLogo?: string;
            storeName: string;
            yzfMpSign?: string;
            yzfSign?: string;
        };
        StoreEditDTO: {
            companyAddress: string;
            companyAddressIdPath?: string;
            companyAddressPath?: string;
            companyEmail?: string;
            companyName: string;
            companyPhone?: string;
            ddCode?: string;
            /** Format: int32 */
            employeeNum?: number;
            goodsManagementCategory: string;
            legalId: string;
            legalName: string;
            legalPhoto: string;
            licencePhoto: string;
            licenseNum?: string;
            linkName: string;
            linkPhone: string;
            /** Format: double */
            registeredCapital?: number;
            salesConsigneeAddressId?: string;
            salesConsigneeAddressPath?: string;
            salesConsigneeDetail?: string;
            salesConsigneeMobile?: string;
            salesConsigneeName?: string;
            scope?: string;
            selfOperated: boolean;
            settlementBankAccountName: string;
            settlementBankAccountNum: string;
            settlementBankBranchName: string;
            settlementBankJointName: string;
            settlementCycle?: string;
            storeAddressDetail?: string;
            storeAddressIdPath?: string;
            storeAddressPath?: string;
            storeCenter?: string;
            storeDesc: string;
            storeDisable?: string;
            storeId: string;
            storeLogo?: string;
            storeName: string;
            yzfMpSign?: string;
            yzfSign?: string;
        };
        StoreFlowVO: {
            /** Format: double */
            bargainSettlementPrice?: number;
            /** Format: double */
            billPrice?: number;
            /** Format: date-time */
            billTime?: string;
            categoryId?: string;
            /** Format: double */
            commissionPrice?: number;
            /** Format: date-time */
            createTime?: string;
            /** Format: double */
            distributionRebate?: number;
            /** Format: double */
            finalPrice?: number;
            flowType?: string;
            fullRefund?: boolean;
            /** Format: double */
            giftCardSubsidyPrice?: number;
            goodsId?: string;
            goodsName?: string;
            id?: string;
            image?: string;
            memberId?: string;
            memberName?: string;
            /** Format: int32 */
            num?: number;
            orderItemSn?: string;
            orderPromotionType?: string;
            orderSn?: string;
            /** Format: double */
            paidMemberSubsidyPrice?: number;
            paymentName?: string;
            /** Format: double */
            pointSettlementPrice?: number;
            profitSharing?: string;
            profitSharingStatus?: string;
            refundSn?: string;
            /** Format: double */
            settlementBasePrice?: number;
            /** Format: double */
            siteCouponCommission?: number;
            /** Format: double */
            siteCouponPoint?: number;
            /** Format: double */
            siteCouponPrice?: number;
            skuId?: string;
            sn?: string;
            specs?: string;
            storeId?: string;
            storeName?: string;
            transactionId?: string;
        };
        StoreManagementCategoryVO: {
            /** Format: double */
            commissionRate?: number;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            id?: string;
            image?: string;
            /** Format: int32 */
            level?: number;
            name?: string;
            parentId?: string;
            selected?: boolean;
            sortOrder?: number;
            supportChannel?: boolean;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        StoreMenu: {
            frontRoute?: string;
            id?: string;
            /** Format: int32 */
            level?: number;
            name?: string;
            parentId?: string;
            path?: string;
            permission?: string;
            /** Format: double */
            sortOrder?: number;
            title?: string;
        };
        StoreMenuVO: {
            children?: components["schemas"]["StoreMenuVO"][];
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            frontRoute?: string;
            id?: string;
            /** Format: int32 */
            level?: number;
            name?: string;
            parentId?: string;
            path?: string;
            permission?: string;
            /** Format: double */
            sortOrder?: number;
            title?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        StoreMessageQueryVO: {
            messageId?: string;
            status?: string;
            storeId?: string;
        };
        StoreMessageVO: {
            content?: string;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            messageId?: string;
            status?: string;
            storeId?: string;
            storeName?: string;
            title?: string;
        };
        StorePerformanceReportVO: {
            /** Format: double */
            avgOrderPrice?: number;
            /** Format: double */
            discountAmount?: number;
            /** Format: double */
            discountRate?: number;
            /** Format: double */
            momDiff?: number;
            momRate?: string;
            /** Format: double */
            operatingIncome?: number;
            /** Format: double */
            operatingIncomePercent?: number;
            orderConversionRate?: string;
            /** Format: double */
            payAmount?: number;
            payConversionRate?: string;
            /** Format: int64 */
            payOrderCount?: number;
            /** Format: double */
            refundAmount?: number;
            /** Format: int64 */
            refundCount?: number;
            reportDate?: string;
            storeId?: string;
            storeName?: string;
            /** Format: double */
            turnover?: number;
            /** Format: double */
            yoyDiff?: number;
            yoyRate?: string;
        };
        StoreRole: {
            defaultRole?: boolean;
            description?: string;
            id?: string;
            name: string;
        };
        StoreSearchParams: {
            endDate?: string;
            memberName?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            selfOperated?: boolean;
            sort?: string;
            startDate?: string;
            storeDisable?: string;
            storeName?: string;
        };
        StoreSettlementSummaryVO: {
            /** Format: double */
            billPrice?: number;
            /** Format: double */
            checkBillAmount?: number;
            /** Format: double */
            commissionPrice?: number;
            /** Format: double */
            completeBillAmount?: number;
            /** Format: double */
            distributionCommission?: number;
            /** Format: double */
            giftCardSubsidy?: number;
            /** Format: double */
            orderPrice?: number;
            /** Format: double */
            outBillAmount?: number;
            /** Format: double */
            refundPrice?: number;
            /** Format: double */
            siteCouponCommission?: number;
            storeId?: string;
            storeName?: string;
        };
        StoreStatisticsDataVO: {
            num?: string;
            /** Format: double */
            price?: number;
            storeId?: string;
            storeName?: string;
        };
        StoreVO: {
            /** Format: int32 */
            collectionNum?: number;
            /** Format: date-time */
            createTime?: string;
            /** Format: double */
            deliveryScore?: number;
            /** Format: double */
            descriptionScore?: number;
            /** Format: int32 */
            goodsNum?: number;
            id?: string;
            memberId?: string;
            memberName?: string;
            nickName?: string;
            /** Format: int64 */
            orderNum?: number;
            pageShow?: boolean;
            selfOperated?: boolean;
            selfPickFlag?: boolean;
            /** Format: double */
            serviceScore?: number;
            storeAddressDetail?: string;
            storeAddressIdPath?: string;
            storeAddressPath?: string;
            storeCenter?: string;
            storeDesc?: string;
            storeDisable?: string;
            /** Format: date-time */
            storeEndTime?: string;
            storeLogo?: string;
            storeName?: string;
        };
        StudioVO: {
            anchorName?: string;
            anchorWechat?: string;
            commodityList?: components["schemas"]["Commodity"][];
            coverImg?: string;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            endTime?: string;
            feedsImg?: string;
            id?: string;
            mediaUrl?: string;
            name?: string;
            qrCodeUrl?: string;
            recommend?: boolean;
            roomGoodsList?: string;
            /** Format: int32 */
            roomGoodsNum?: number;
            /** Format: int32 */
            roomId?: number;
            shareImg?: string;
            startTime?: string;
            status?: string;
            storeId?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        TimedTaskUpdateDTO: {
            cron?: string;
            id: string;
            status?: boolean;
        };
        TimedTaskVO: {
            beanName?: string;
            cron?: string;
            description?: string;
            group?: string;
            id?: string;
            /** Format: int64 */
            lastExecCost?: number;
            lastExecError?: string;
            /** Format: int32 */
            lastExecStatus?: number;
            /** Format: date-time */
            lastExecTime?: string;
            methodName?: string;
            name?: string;
            status?: boolean;
        };
        Token: {
            accessToken?: string;
            refreshToken?: string;
        };
        Traces: {
            logisticCode?: string;
            shipper?: string;
            traces?: {
                [key: string]: unknown;
            }[];
        };
        TradeTrendVO: {
            /** Format: date-time */
            date?: string;
            /** Format: double */
            orderAmount?: number;
            /** Format: int64 */
            orderNum?: number;
            /** Format: double */
            paymentAmount?: number;
            /** Format: int64 */
            paymentOrderNum?: number;
            /** Format: int64 */
            refundOrderNum?: number;
            /** Format: double */
            refundOrderPrice?: number;
        };
        UserRole: {
            roleId?: string;
            userId?: string;
        };
        UserRoleVO: {
            id?: string;
            roleId?: string;
            userId?: string;
        };
        VerificationSource: {
            id?: string;
            name?: string;
            resource?: string;
            type?: string;
        };
        VerificationSourceVO: {
            /** Format: date-time */
            createTime?: string;
            id?: string;
            name?: string;
            resource?: string;
            type?: string;
        };
        WalletLogVO: {
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            detail?: string;
            id?: string;
            memberId?: string;
            memberName?: string;
            /** Format: double */
            money?: number;
            serviceType?: string;
        };
        WechatMPMessage: {
            code?: string;
            enable?: boolean;
            id?: string;
            keywords?: string;
            keywordsText?: string;
            name?: string;
            orderStatus?: string;
            sceneCode?: string;
            templateId?: string;
        };
        WechatMPMessageVO: {
            code?: string;
            /** Format: date-time */
            createTime?: string;
            enable?: boolean;
            id?: string;
            keywords?: string;
            keywordsText?: string;
            name?: string;
            orderStatus?: string;
            sceneCode?: string;
            templateId?: string;
        };
        WechatMessage: {
            code?: string;
            enable?: boolean;
            first?: string;
            id?: string;
            keywords?: string;
            name?: string;
            orderStatus?: string;
            remark?: string;
            sceneCode?: string;
        };
        WechatMessageVO: {
            code?: string;
            /** Format: date-time */
            createTime?: string;
            enable?: boolean;
            first?: string;
            id?: string;
            keywords?: string;
            name?: string;
            orderStatus?: string;
            remark?: string;
            sceneCode?: string;
        };
        WechatOrderSearchParams: {
            buyerName?: string;
            clientType?: string;
            commentStatus?: string;
            consigneeMobile?: string;
            /** Format: date-time */
            endDate?: string;
            flowPrice?: string;
            goodsName?: string;
            /** @enum {string} */
            goodsType?: "PHYSICAL_GOODS,VIRTUAL_GOODS,E_COUPON,APPOINTMENT_GOODS";
            keywords?: string;
            liveRoomId?: string;
            memberId?: string;
            notConvert?: boolean;
            order?: string;
            orderPromotionType?: string;
            orderSn?: string;
            orderStatus?: string;
            orderStatusList?: string[];
            /** @enum {string} */
            orderType?: "NORMAL,VIRTUAL,GIFT,GROUP_BUY,POINT";
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            parentOrderSn?: string;
            payStatus?: string;
            paymentMethod?: string;
            /** Format: date-time */
            paymentTime?: string;
            promotionId?: string;
            shipName?: string;
            sort?: string;
            /** Format: date-time */
            startDate?: string;
            storeId?: string;
            storeName?: string;
            tag?: string;
            wechatSyncStatus?: string;
        };
        WechatOrderSyncLogVO: {
            /** Format: date-time */
            createTime?: string;
            /** Format: int64 */
            durationMs?: number;
            errorCode?: string;
            errorMessage?: string;
            /** Format: date-time */
            finishTime?: string;
            id?: string;
            operation?: string;
            operatorId?: string;
            operatorName?: string;
            orderSn?: string;
            requestHash?: string;
            status?: string;
            summary?: string;
            transactionId?: string;
            triggerType?: string;
        };
        WechatOrderVO: {
            allowOperationVO?: components["schemas"]["AllowOperation"];
            clientType?: string;
            consigneeMobile?: string;
            consigneeName?: string;
            /** Format: date-time */
            createTime?: string;
            deliverStatus?: string;
            deliveryMethod?: string;
            /** Format: double */
            flowPrice?: number;
            groupIsRefund?: string;
            groupRefundPrice?: string;
            memberId?: string;
            memberName?: string;
            orderItems?: components["schemas"]["OrderItemVO"][];
            orderPromotionType?: string;
            orderStatus?: string;
            orderType?: string;
            payStatus?: string;
            paymentMethod?: string;
            /** Format: date-time */
            paymentTime?: string;
            pickupCardId?: string;
            sellerRemark?: string;
            sn?: string;
            storeId?: string;
            storeName?: string;
            wechatSyncError?: string;
            /** @enum {string} */
            wechatSyncStatus?: "UNCHECKED" | "PENDING" | "PROCESSING" | "SUCCESS" | "FAILED";
            /** Format: date-time */
            wechatSyncTime?: string;
        };
        WxChannelCategory: {
            id?: string;
            materials?: string;
            platformCategoryId?: string;
            platformCategoryName?: string;
            status?: string;
            wxCategoryId?: string;
            wxCategoryName?: string;
        };
        WxChannelCategorySubmitDTO: {
            items: components["schemas"]["WxChannelCategorySubmitItemDTO"][];
        };
        WxChannelCategorySubmitItemDTO: {
            materials?: string;
            platformCategoryId: string;
            platformCategoryName: string;
            wxCategoryId: string;
            wxCategoryName: string;
        };
        WxChannelCategoryVO: {
            /** Format: date-time */
            createTime?: string;
            id?: string;
            materials?: string;
            platformCategoryId?: string;
            platformCategoryName?: string;
            status?: string;
            wxCategoryId?: string;
            wxCategoryName?: string;
        };
        WxChannelGoods: {
            categoryId?: string;
            categoryName?: string;
            /** Format: double */
            channelPrice?: number;
            /** Format: double */
            costPrice?: number;
            goodsId?: string;
            goodsImage?: string;
            goodsName?: string;
            id?: string;
            skuId?: string;
            status?: string;
            /** Format: int32 */
            stock?: number;
            storeId?: string;
            storeName?: string;
        };
        WxChannelGoodsSearchParams: {
            goodsName?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            sort?: string;
            status?: string;
        };
        WxChannelGoodsVO: {
            categoryId?: string;
            categoryName?: string;
            /** Format: double */
            channelPrice?: number;
            /** Format: double */
            costPrice?: number;
            /** Format: date-time */
            createTime?: string;
            goodsId?: string;
            goodsImage?: string;
            goodsName?: string;
            id?: string;
            skuId?: string;
            status?: string;
            /** Format: int32 */
            stock?: number;
            storeId?: string;
            storeName?: string;
        };
        WxChannelOrderSearchParams: {
            channelOrderSn?: string;
            /** Format: int64 */
            endTime?: number;
            goodsName?: string;
            memberNickName?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            scene?: string;
            sort?: string;
            /** Format: int64 */
            startTime?: number;
            status?: string;
        };
        WxChannelOrderVO: {
            /** Format: double */
            amount?: number;
            channelName?: string;
            channelOrderSn?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            memberId?: string;
            memberNickName?: string;
            orderSn?: string;
            scene?: string;
            status?: string;
        };
        WxChannelOverviewDailyVO: {
            date?: string;
            /** Format: double */
            liveRefund?: number;
            /** Format: double */
            liveSales?: number;
            /** Format: double */
            totalRefund?: number;
            /** Format: double */
            totalSales?: number;
            /** Format: double */
            windowRefund?: number;
            /** Format: double */
            windowSales?: number;
        };
        WxChannelOverviewSummaryVO: {
            /** Format: double */
            liveRefund?: number;
            /** Format: double */
            liveSales?: number;
            /** Format: double */
            totalRefund?: number;
            /** Format: double */
            totalSales?: number;
            /** Format: double */
            windowRefund?: number;
            /** Format: double */
            windowSales?: number;
        };
        WxChannelRefundSearchParams: {
            channelOrderSn?: string;
            channelRefundSn?: string;
            /** Format: int64 */
            endTime?: number;
            goodsName?: string;
            memberNickName?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            scene?: string;
            sort?: string;
            /** Format: int64 */
            startTime?: number;
            status?: string;
        };
        WxChannelRefundVO: {
            /** Format: double */
            amount?: number;
            channelOrderSn?: string;
            channelRefundSn?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            memberId?: string;
            memberNickName?: string;
            scene?: string;
            status?: string;
        };
        WxChannelsCategoryDTO: {
            /** Format: int64 */
            firstCatId?: number;
            firstCatName?: string;
            productQualification?: string;
            /** Format: int32 */
            productQualificationType?: number;
            qualification?: string;
            /** Format: int32 */
            qualificationType?: number;
            /** Format: int64 */
            secondCatId?: number;
            secondCatName?: string;
            /** Format: int64 */
            thirdCatId?: number;
            thirdCatName?: string;
        };
        WxChannelsSetting: {
            apiBase?: string;
            appId?: string;
            appSecret?: string;
            tokenUrl?: string;
        };
    };
    responses: never;
    parameters: never;
    requestBodies: never;
    headers: never;
    pathItems: never;
}
export type $defs = Record<string, never>;
export interface operations {
    getOrderExtDetail: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                orderSn: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageAppointmentBuyerOrderDetailVO"];
                };
            };
        };
    };
    noShowRefund: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                orderSn: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["AppointmentNoShowRefundDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    platformRefund: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                orderSn: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["AppointmentPlatformRefundDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getSettings: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageAppointmentOrderSetting"];
                };
            };
        };
    };
    saveSettings: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["AppointmentOrderSetting"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    pageWorkOrders: {
        parameters: {
            query: {
                params: components["schemas"]["AppointmentWorkOrderSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageAppointmentWorkOrderVO"];
                };
            };
        };
    };
    page_20: {
        parameters: {
            query: {
                auditStatus: string;
                name: string;
                pageVO: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageCommodityVO"];
                };
            };
        };
    };
    page_19: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
                status: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageStudioVO"];
                };
            };
        };
    };
    recommend: {
        parameters: {
            query: {
                recommend: boolean;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    studioInfo: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                studioId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageStudioVO"];
                };
            };
        };
    };
    getFileList: {
        parameters: {
            query: {
                fileOwnerDTO: components["schemas"]["FileOwnerDTO"];
                title?: string;
            };
            header: {
                accessToken: string;
            };
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageFile"];
                };
            };
        };
    };
    delete_15: {
        parameters: {
            query?: never;
            header: {
                accessToken: string;
            };
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    upload_1: {
        parameters: {
            query: {
                id: string;
                newName: string;
            };
            header: {
                accessToken: string;
            };
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageFile"];
                };
            };
        };
    };
    getSceneFileList: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListFileDirectoryDTO"];
                };
            };
        };
    };
    editSceneFileList: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["FileDirectory"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageFileDirectory"];
                };
            };
        };
    };
    addSceneFileList: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["FileDirectory"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageFileDirectory"];
                };
            };
        };
    };
    deleteSceneFileList: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getAllCity: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListRegionVO"];
                };
            };
        };
    };
    getItem_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListRegionVO"];
                };
            };
        };
    };
    getItemByLastName: {
        parameters: {
            query: {
                lastName: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageString"];
                };
            };
        };
    };
    getRegion: {
        parameters: {
            query: {
                cityCode: string;
                townName: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    baseSetting: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    themeSetting: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getSliderImage: {
        parameters: {
            query?: never;
            header: {
                uuid: string;
            };
            path: {
                verificationEnums: "LOGIN" | "REGISTER" | "FIND_USER" | "UPDATE_PASSWORD" | "WALLET_PASSWORD" | "BIND_MOBILE";
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    verificationImage: {
        parameters: {
            query: {
                xPos: number;
            };
            header: {
                uuid: string;
            };
            path: {
                verificationEnums: "LOGIN" | "REGISTER" | "FIND_USER" | "UPDATE_PASSWORD" | "WALLET_PASSWORD" | "BIND_MOBILE";
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    upload: {
        parameters: {
            query: {
                base64: string;
                directoryPath?: string;
                file: string;
            };
            header: {
                accessToken: string;
            };
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    audit_5: {
        parameters: {
            query: {
                result: string;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionCashVO"];
                };
            };
        };
    };
    get_40: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionCashVO"];
                };
            };
        };
    };
    getByPage_44: {
        parameters: {
            query: {
                distributionCashSearchParams: components["schemas"]["DistributionCashSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageDistributionCashVO"];
                };
            };
        };
    };
    queryExport: {
        parameters: {
            query: {
                distributionCashSearchParams: components["schemas"]["DistributionCashSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    page_18: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                params: components["schemas"]["DistributionCustomerRelationSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageDistributionCustomerRelationVO"];
                };
            };
        };
    };
    logPage: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                params: components["schemas"]["DistributionCustomerRelationLogSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageDistributionCustomerRelationLogVO"];
                };
            };
        };
    };
    rebind: {
        parameters: {
            query: {
                distributionId: string;
                memberId: string;
                reason?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    unbind: {
        parameters: {
            query: {
                memberId: string;
                reason?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    detail_5: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionCustomerRelationDetailVO"];
                };
            };
        };
    };
    logs_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListDistributionCustomerRelationLogVO"];
                };
            };
        };
    };
    audit_3: {
        parameters: {
            query: {
                status: string;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_43: {
        parameters: {
            query: {
                distributionSearchParams: components["schemas"]["DistributionSearchParams"];
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageDistributionVO"];
                };
            };
        };
    };
    createMember: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DistributionMemberCreateDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionMemberVO"];
                };
            };
        };
    };
    batchUpdateGrade: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DistributionMemberBatchGradeDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    updateMember: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DistributionMemberUpdateDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionMemberVO"];
                };
            };
        };
    };
    getMemberDetail: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionMemberDetailVO"];
                };
            };
        };
    };
    exportMembers: {
        parameters: {
            query: {
                distributionSearchParams: components["schemas"]["DistributionSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    getMemberPage: {
        parameters: {
            query: {
                distributionSearchParams: components["schemas"]["DistributionSearchParams"];
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageDistributionMemberVO"];
                };
            };
        };
    };
    resume: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    retreat: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    update_27: {
        parameters: {
            query: {
                distribution: components["schemas"]["Distribution"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionVO"];
                };
            };
        };
    };
    audit_2: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DistributionGoodsAuditDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delAllByIds_17: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_42: {
        parameters: {
            query: {
                distributionGoodsSearchParams: components["schemas"]["DistributionGoodsSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageDistributionGoodsVO"];
                };
            };
        };
    };
    list_4: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListDistributionGradeVO"];
                };
            };
        };
    };
    saveAll: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DistributionGrade"][];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delete_14: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    page_17: {
        parameters: {
            query: {
                params: components["schemas"]["DistributionGradeHistorySearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageDistributionGradeHistoryVO"];
                };
            };
        };
    };
    pageBatches: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageDistributionImportBatchVO"];
                };
            };
        };
    };
    downloadFailItems: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                batchId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    pageItems: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                status?: string;
            };
            header?: never;
            path: {
                batchId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageDistributionImportItemVO"];
                };
            };
        };
    };
    importExcel: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: {
            content: {
                "multipart/form-data": {
                    /** Format: binary */
                    file: string;
                };
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionImportBatchVO"];
                };
            };
        };
    };
    downloadTemplate: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    get_39: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionOrderVO"];
                };
            };
        };
    };
    getByPage_41: {
        parameters: {
            query: {
                distributionOrderSearchParams: components["schemas"]["DistributionOrderSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageDistributionOrderVO"];
                };
            };
        };
    };
    reprocessRewards: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                orderSn: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    audit_1: {
        parameters: {
            query: {
                pass: boolean;
                remark?: string;
            };
            header?: never;
            path: {
                applicationId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    savePlan: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DistributionRecruitSetting"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionRecruitSetting"];
                };
            };
        };
    };
    currentPlan: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionRecruitSetting"];
                };
            };
        };
    };
    publish: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                planId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionRecruitSetting"];
                };
            };
        };
    };
    publishedPlan: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionRecruitSetting"];
                };
            };
        };
    };
    getCustomer: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionCustomerSetting"];
                };
            };
        };
    };
    putCustomer: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DistributionCustomerSetting"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getFeaturedGoods: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionFeaturedGoodsSettingVO"];
                };
            };
        };
    };
    putFeaturedGoods: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DistributionFeaturedGoodsSettingSaveDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getInviteCard: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionInviteCardSetting"];
                };
            };
        };
    };
    putInviteCard: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DistributionInviteCardSetting"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getPromotionPoster: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionPromotionPosterSetting"];
                };
            };
        };
    };
    putPromotionPoster: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DistributionPromotionPosterSetting"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getRecruit: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionRecruitSetting"];
                };
            };
        };
    };
    putRecruit: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DistributionRecruitSetting"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getSettlement: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionSettlementSetting"];
                };
            };
        };
    };
    putSettlement: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DistributionSettlementSetting"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    page_16: {
        parameters: {
            query: {
                bizSn?: string;
                bizType?: string;
                distributionId?: string;
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageDistributionWalletLogVO"];
                };
            };
        };
    };
    exportBillList: {
        parameters: {
            query: {
                params: components["schemas"]["BillSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    batchDownloadBills: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": string[];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    exportPaymentFlow: {
        parameters: {
            query: {
                order: components["schemas"]["Order"];
                searchVO: components["schemas"]["SearchVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    exportRefundFlow: {
        parameters: {
            query: {
                entity: components["schemas"]["RefundLog"];
                searchVO: components["schemas"]["SearchVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    paymentMethod: {
        parameters: {
            query: {
                params: components["schemas"]["FinanceReportSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListPaymentMethodSummaryVO"];
                };
            };
        };
    };
    exportPaymentMethod: {
        parameters: {
            query: {
                params: components["schemas"]["FinanceReportSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    platformReport: {
        parameters: {
            query: {
                params: components["schemas"]["FinanceReportSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListPlatformPeriodReportVO"];
                };
            };
        };
    };
    exportPlatformReport: {
        parameters: {
            query: {
                params: components["schemas"]["FinanceReportSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    settlementLedger: {
        parameters: {
            query: {
                params: components["schemas"]["FinanceReportSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListSettlementLedgerVO"];
                };
            };
        };
    };
    exportSettlementLedger: {
        parameters: {
            query: {
                params: components["schemas"]["FinanceReportSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    storeSettlement: {
        parameters: {
            query: {
                params: components["schemas"]["FinanceReportSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListStoreSettlementSummaryVO"];
                };
            };
        };
    };
    exportStoreSettlement: {
        parameters: {
            query: {
                params: components["schemas"]["FinanceReportSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    exportWalletLog: {
        parameters: {
            query?: {
                endDate?: string;
                memberId?: string;
                memberName?: string;
                startDate?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    save_18: {
        parameters: {
            query: {
                brand: components["schemas"]["BrandVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBrandVO"];
                };
            };
        };
    };
    getAll_4: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListBrandVO"];
                };
            };
        };
    };
    delAllByIds_16: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    disable_3: {
        parameters: {
            query: {
                disable: boolean;
            };
            header?: never;
            path: {
                brandId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_38: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBrandVO"];
                };
            };
        };
    };
    getByPage_40: {
        parameters: {
            query: {
                page: components["schemas"]["BrandPageDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageBrandVO"];
                };
            };
        };
    };
    update_26: {
        parameters: {
            query: {
                brand: components["schemas"]["BrandVO"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBrandVO"];
                };
            };
        };
    };
    updateCategory: {
        parameters: {
            query: {
                category: components["schemas"]["CategoryVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageCategoryVO"];
                };
            };
        };
    };
    saveCategory: {
        parameters: {
            query: {
                category: components["schemas"]["Category"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageCategoryVO"];
                };
            };
        };
    };
    list_3: {
        parameters: {
            query: {
                categorySearchParams: components["schemas"]["CategorySearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListCategoryVO"];
                };
            };
        };
    };
    disable_2: {
        parameters: {
            query: {
                enableOperations: boolean;
                goodsId: string;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delAllByIds_15: {
        parameters: {
            query: {
                "undefined": string;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    list_2: {
        parameters: {
            query: {
                "undefined": string;
            };
            header?: never;
            path: {
                parentId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListCategoryVO"];
                };
            };
        };
    };
    getBrandCategory: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                brandId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListCategoryVO"];
                };
            };
        };
    };
    saveBrandCategory: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                brandId: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": string[];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    auth: {
        parameters: {
            query: {
                authFlag: string;
                goodsId: string;
                goodsIds: string[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getAuthPage: {
        parameters: {
            query: {
                goodsSearchParams: components["schemas"]["GoodsSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageGoodsVO"];
                };
            };
        };
    };
    get_37: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageGoodsVO"];
                };
            };
        };
    };
    getGoodsNumVO: {
        parameters: {
            query: {
                goodsSearchParams: components["schemas"]["GoodsSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageGoodsNumVO"];
                };
            };
        };
    };
    getByPage_39: {
        parameters: {
            query: {
                goodsSearchParams: components["schemas"]["GoodsSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageGoodsVO"];
                };
            };
        };
    };
    cancelSchedule: {
        parameters: {
            query: {
                status: "UPPER" | "DOWN";
            };
            header?: never;
            path: {
                goodsId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    submitSearchParamRebuild: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageRebuildStatus"];
                };
            };
        };
    };
    getSearchParamRebuildStatus: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageRebuildStatus"];
                };
            };
        };
    };
    rebuildSearchParamByGoodsId: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                goodsId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageInteger"];
                };
            };
        };
    };
    getSkuByPage: {
        parameters: {
            query: {
                goodsSearchParams: components["schemas"]["GoodsSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageGoodsSkuVO"];
                };
            };
        };
    };
    underGoods: {
        parameters: {
            query: {
                goodsId: string[];
                reason: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    unpGoods: {
        parameters: {
            query: {
                goodsId: string[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    batchUpdateVirtualSales: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["GoodsVirtualSalesDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    updateVirtualSales: {
        parameters: {
            query: {
                virtualSales: number;
            };
            header?: never;
            path: {
                skuId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    add_13: {
        parameters: {
            query: {
                goodsGroup: components["schemas"]["GoodsGroup"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delete_13: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_36: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageGoodsGroupVO"];
                };
            };
        };
    };
    getByPage_38: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageGoodsGroupVO"];
                };
            };
        };
    };
    update_25: {
        parameters: {
            query: {
                goodsGroup: components["schemas"]["GoodsGroup"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    addGoods: {
        parameters: {
            query: {
                goodsIds: string;
            };
            header?: never;
            path: {
                groupId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getGoodsByGroup: {
        parameters: {
            query: {
                goodsSearchParams: components["schemas"]["GoodsSearchParams"];
            };
            header?: never;
            path: {
                groupId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageGoodsVO"];
                };
            };
        };
    };
    getByPage_8: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageGoodsUnitVO"];
                };
            };
        };
    };
    save_17: {
        parameters: {
            query: {
                goodsUnit: components["schemas"]["GoodsUnit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageGoodsUnitVO"];
                };
            };
        };
    };
    delete_12: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getById_4: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageGoodsUnitVO"];
                };
            };
        };
    };
    update_24: {
        parameters: {
            query: {
                goodsUnit: components["schemas"]["GoodsUnit"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageGoodsUnitVO"];
                };
            };
        };
    };
    page_3: {
        parameters: {
            query: {
                goodsParamsSearchDTO: components["schemas"]["GoodsParamsSearchDTO"];
                pageVo?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageGoodsParamsVO"];
                };
            };
        };
    };
    update_23: {
        parameters: {
            query: {
                parameters: components["schemas"]["GoodsParamsDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageGoodsParamsDTO"];
                };
            };
        };
    };
    save_3: {
        parameters: {
            query: {
                parameters: components["schemas"]["GoodsParamsDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageGoodsParamsDTO"];
                };
            };
        };
    };
    page_15: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageGoodsParamsDTO"];
                };
            };
        };
    };
    delById_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    page_2: {
        parameters: {
            query: {
                specificationSearchDTO: components["schemas"]["SpecificationSearchDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageSpecificationVO"];
                };
            };
        };
    };
    update_22: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["SpecificationDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageSpecificationDTO"];
                };
            };
        };
    };
    save_2: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["SpecificationDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageSpecificationDTO"];
                };
            };
        };
    };
    detail_4: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageSpecificationVO"];
                };
            };
        };
    };
    delById: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getHotWords: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    setHotWords: {
        parameters: {
            query: {
                hotWords: components["schemas"]["HotWordsDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    deleteWords: {
        parameters: {
            query: {
                words: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    deleteWords_2: {
        parameters: {
            query: {
                historySearchParams: components["schemas"]["HistorySearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    deleteWords_1: {
        parameters: {
            query: {
                hotWordsSearchParams: components["schemas"]["HotWordsSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    liveBlockPage: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageLiveBlockVO"];
                };
            };
        };
    };
    blockUser: {
        parameters: {
            query: {
                liveRoomId: string;
                reason: string;
                userId: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    unblockUser: {
        parameters: {
            query: {
                liveRoomId: string;
                userId: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    saveBatch_1: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["LiveCoupon"][];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    removeBatch_1: {
        parameters: {
            query: {
                ids: string[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByLiveId_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                liveId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListLiveCouponVO"];
                };
            };
        };
    };
    setRecommend_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    cancelRecommend_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByCouponId: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                couponId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageLiveCouponVO"];
                };
            };
        };
    };
    saveBatch: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["LiveGoods"][];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    removeBatch: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": string[];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByCache: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                liveId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListLiveGoodsVO"];
                };
            };
        };
    };
    getByIds: {
        parameters: {
            query: {
                ids: string[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListLiveGoodsVO"];
                };
            };
        };
    };
    getByLiveId: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                liveId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListLiveGoodsVO"];
                };
            };
        };
    };
    getPopularity_1: {
        parameters: {
            query: {
                liveId: string;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageLong"];
                };
            };
        };
    };
    setPopularity: {
        parameters: {
            query: {
                liveId: string;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    setRecommend: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    cancelRecommend: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getPopularity: {
        parameters: {
            query: {
                liveId: string;
                popularity: number;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    batchUpdateShowStatus: {
        parameters: {
            query: {
                ids: string[];
                show: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    setSoldOut: {
        parameters: {
            query: {
                soldOutFlag: boolean;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getById_3: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageLiveGoodsVO"];
                };
            };
        };
    };
    authMessage: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["LiveMessage"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageLiveMessageVO"];
                };
            };
        };
    };
    getByPage_37: {
        parameters: {
            query: {
                liveMessageSearchDTO: components["schemas"]["LiveMessageSearchDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageLiveMessageVO"];
                };
            };
        };
    };
    getById_2: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageLiveMessageVO"];
                };
            };
        };
    };
    removeByUserId: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                liveId: string;
                userId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    queryLiveOrder: {
        parameters: {
            query: {
                orderSearchParams: components["schemas"]["OrderSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageOrderSimpleVO"];
                };
            };
        };
    };
    statistics: {
        parameters: {
            query: {
                liveRoomId: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageLiveOrderStatisticsVO"];
                };
            };
        };
    };
    save_16: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["LiveRoom"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageLiveRoomVO"];
                };
            };
        };
    };
    endLiveStream: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getList: {
        parameters: {
            query: {
                liveRoomSearchDTO: components["schemas"]["LiveRoomSearchDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListLiveRoomVO"];
                };
            };
        };
    };
    getByPage_36: {
        parameters: {
            query: {
                liveRoomSearchDTO: components["schemas"]["LiveRoomSearchDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageLiveRoomVO"];
                };
            };
        };
    };
    pollingData: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageLivePollingDataVO"];
                };
            };
        };
    };
    startLiveStream: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getById: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageLiveRoomVO"];
                };
            };
        };
    };
    update_21: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["LiveRoom"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageLiveRoomVO"];
                };
            };
        };
    };
    delete_4: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    muteUser: {
        parameters: {
            query: {
                liveUserid: string;
                muteFlag: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_35: {
        parameters: {
            query: {
                liveUserSearchDTO: components["schemas"]["LiveUserSearchDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageLiveUserVO"];
                };
            };
        };
    };
    editShippingAddress: {
        parameters: {
            query: {
                dto: components["schemas"]["MemberAddressSaveDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberAddressVO"];
                };
            };
        };
    };
    addShippingAddress: {
        parameters: {
            query: {
                dto: components["schemas"]["MemberAddressSaveDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberAddressVO"];
                };
            };
        };
    };
    delShippingAddressById: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_34: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path: {
                memberId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberAddressVO"];
                };
            };
        };
    };
    add_12: {
        parameters: {
            query: {
                memberBenefit: components["schemas"]["MemberBenefit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delete_11: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    deliveries: {
        parameters: {
            query: {
                memberId?: string;
                page: components["schemas"]["PageVO"];
                status?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    retry_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_35: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberBenefitDetailVO"];
                };
            };
        };
    };
    getByPage_33: {
        parameters: {
            query: {
                keyword?: string;
                page: components["schemas"]["PageVO"];
                state?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberBenefitVO"];
                };
            };
        };
    };
    grantRecordsGetByPage: {
        parameters: {
            query: {
                gradeId?: string;
                mobile?: string;
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberBenefitGrantRecordVO"];
                };
            };
        };
    };
    list_1: {
        parameters: {
            query?: {
                onlyOpen?: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListMemberBenefitVO"];
                };
            };
        };
    };
    updateState_1: {
        parameters: {
            query: {
                state: string;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    types: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListEnumValueVO"];
                };
            };
        };
    };
    update_20: {
        parameters: {
            query: {
                memberBenefit: components["schemas"]["MemberBenefit"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delete_3: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageObject"];
                };
            };
        };
    };
    get_34: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberEvaluationVO"];
                };
            };
        };
    };
    getByPage_32: {
        parameters: {
            query: {
                evaluationQueryParams: components["schemas"]["EvaluationQueryParams"];
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberEvaluationListVO"];
                };
            };
        };
    };
    updateStatus_2: {
        parameters: {
            query: {
                status: string;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    updateTop: {
        parameters: {
            query: {
                top: boolean;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    add_11: {
        parameters: {
            query: {
                memberGrade: components["schemas"]["MemberGrade"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delete_10: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getExperienceByPage: {
        parameters: {
            query: {
                mobile?: string;
                page: components["schemas"]["PageVO"];
                ruleKey?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberExperienceLogVO"];
                };
            };
        };
    };
    get_33: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberGradeDetailVO"];
                };
            };
        };
    };
    getByPage_31: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListMemberGradeVO"];
                };
            };
        };
    };
    getShareBuyLogByPage: {
        parameters: {
            query: {
                endTime?: string;
                mobile?: string;
                page: components["schemas"]["PageVO"];
                startTime?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberShareBuyLogVO"];
                };
            };
        };
    };
    getShareLogByPage: {
        parameters: {
            query: {
                endTime?: string;
                mobile?: string;
                page: components["schemas"]["PageVO"];
                startTime?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberShareLogVO"];
                };
            };
        };
    };
    updateState: {
        parameters: {
            query: {
                state: string;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    update_19: {
        parameters: {
            query: {
                memberGrade: components["schemas"]["MemberGrade"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getBenefits: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                gradeId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListMemberBenefitVO"];
                };
            };
        };
    };
    setBenefits: {
        parameters: {
            query?: {
                benefitIds?: string[];
            };
            header?: never;
            path: {
                gradeId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    add_10: {
        parameters: {
            query: {
                memberGroup: components["schemas"]["MemberGroup"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delete_9: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_32: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberGroupVO"];
                };
            };
        };
    };
    getByPage_30: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberGroupVO"];
                };
            };
        };
    };
    update_18: {
        parameters: {
            query: {
                memberGroup: components["schemas"]["MemberGroup"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    setUserGroups: {
        parameters: {
            query: {
                groupIds: string[];
            };
            header?: never;
            path: {
                memberId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    setUsersGroups: {
        parameters: {
            query: {
                groupIds: string[];
                memberIds: string[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    removeUser: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                groupId: string;
                memberId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getGroupUsers: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path: {
                groupId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberGroupUserVO"];
                };
            };
        };
    };
    addUsers: {
        parameters: {
            query: {
                memberIds: string[];
            };
            header?: never;
            path: {
                groupId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_29: {
        parameters: {
            query: {
                memberId: string;
                memberName: string;
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberPointsHistoryVO"];
                };
            };
        };
    };
    getMemberPointsHistoryVO: {
        parameters: {
            query: {
                memberId: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberPointsHistoryVO"];
                };
            };
        };
    };
    queryMemberPointsStatistics: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberPointsStatisticsVO"];
                };
            };
        };
    };
    config: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    save_1: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["PaidMemberSetting"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    discountSkus: {
        parameters: {
            query: {
                params: components["schemas"]["GoodsSearchParams"];
                storeIds?: string[];
                storeScope: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    orders: {
        parameters: {
            query: {
                keyword: string;
                memberId: string;
                page: components["schemas"]["PageVO"];
                status: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    resources: {
        parameters: {
            query: {
                ids: string[];
                type: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    importSkus: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": string[];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    deleteAll: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_28: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberNoticeVO"];
                };
            };
        };
    };
    readAll: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    read: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delAllByIds_14: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_31: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberNoticeVO"];
                };
            };
        };
    };
    delAllByIds_13: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_30: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberNoticeLogVO"];
                };
            };
        };
    };
    getAll_3: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListMemberNoticeLogVO"];
                };
            };
        };
    };
    getByPage_27: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberNoticeLogVO"];
                };
            };
        };
    };
    saveOrUpdate_1: {
        parameters: {
            query: {
                memberNoticeLog: components["schemas"]["MemberNoticeLog"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberNoticeLogVO"];
                };
            };
        };
    };
    delAllByIds_12: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_29: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberNoticeSenterVO"];
                };
            };
        };
    };
    getAll_2: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListMemberNoticeSenterVO"];
                };
            };
        };
    };
    getByPage_26: {
        parameters: {
            query: {
                entity: components["schemas"]["MemberNoticeSenter"];
                page: components["schemas"]["PageVO"];
                searchVo: components["schemas"]["SearchVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberNoticeSenterVO"];
                };
            };
        };
    };
    saveOrUpdate: {
        parameters: {
            query: {
                memberNoticeSenter: components["schemas"]["MemberNoticeSenter"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberNoticeSenterVO"];
                };
            };
        };
    };
    save_15: {
        parameters: {
            query: {
                serviceNotice: components["schemas"]["ServiceNotice"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageServiceNoticeVO"];
                };
            };
        };
    };
    getByPage_25: {
        parameters: {
            query: {
                entity: components["schemas"]["ServiceNotice"];
                page: components["schemas"]["PageVO"];
                searchVo: components["schemas"]["SearchVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageServiceNoticeVO"];
                };
            };
        };
    };
    delAllByIds_11: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_13: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageServiceNoticeVO"];
                };
            };
        };
    };
    update_28: {
        parameters: {
            query: {
                serviceNotice: components["schemas"]["ServiceNotice"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageServiceNoticeVO"];
                };
            };
        };
    };
    getAfterSaleNumVO: {
        parameters: {
            query: {
                afterSaleSearchParams: components["schemas"]["AfterSaleSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageAfterSaleNumVO"];
                };
            };
        };
    };
    exportAfterSaleOrder: {
        parameters: {
            query: {
                searchParams: components["schemas"]["AfterSaleSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListAfterSaleVO"];
                };
            };
        };
    };
    get_28: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                sn: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageAfterSaleVO"];
                };
            };
        };
    };
    getDeliveryTraces: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                sn: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageTraces"];
                };
            };
        };
    };
    getStoreAfterSaleAddress: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                sn: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageStoreAfterSaleAddressDTO"];
                };
            };
        };
    };
    getByPage_24: {
        parameters: {
            query: {
                searchParams: components["schemas"]["AfterSaleSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageAfterSaleVO"];
                };
            };
        };
    };
    refund: {
        parameters: {
            query: {
                remark: string;
            };
            header?: never;
            path: {
                afterSaleSn: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageAfterSaleVO"];
                };
            };
        };
    };
    review: {
        parameters: {
            query: {
                actualRefundPrice: number;
                remark: string;
                serviceStatus: string;
            };
            header?: never;
            path: {
                afterSaleSn: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageAfterSaleVO"];
                };
            };
        };
    };
    save_14: {
        parameters: {
            query: {
                afterSaleReason: components["schemas"]["AfterSaleReason"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageAfterSaleReasonVO"];
                };
            };
        };
    };
    delAllByIds_10: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_23: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                serviceType: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageAfterSaleReasonVO"];
                };
            };
        };
    };
    update_17: {
        parameters: {
            query: {
                afterSaleReason: components["schemas"]["AfterSaleReason"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageAfterSaleReasonVO"];
                };
            };
        };
    };
    get_27: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageAfterSaleReasonVO"];
                };
            };
        };
    };
    downLoadDeliverExcel: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    get_26: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBillVO"];
                };
            };
        };
    };
    getByPage_22: {
        parameters: {
            query: {
                billSearchParams: components["schemas"]["BillSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageBillListVO"];
                };
            };
        };
    };
    pay: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getStoreFlow: {
        parameters: {
            query: {
                flowType: string;
                pageVO: components["schemas"]["PageVO"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageStoreFlowVO"];
                };
            };
        };
    };
    get_10: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
                searchParams: components["schemas"]["OrderComplaintSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageOrderComplaintVO"];
                };
            };
        };
    };
    update_16: {
        parameters: {
            query: {
                orderComplainVO: components["schemas"]["OrderComplaintVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageOrderComplaintVO"];
                };
            };
        };
    };
    addCommunication: {
        parameters: {
            query: {
                complainId: string;
                content: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageOrderComplaintCommunicationVO"];
                };
            };
        };
    };
    complete: {
        parameters: {
            query: {
                arbitrationResult: string;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    updateStatus_1: {
        parameters: {
            query: {
                orderComplainVO: components["schemas"]["OrderComplaintOperationParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_25: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageOrderComplaintVO"];
                };
            };
        };
    };
    queryMineOrder: {
        parameters: {
            query: {
                orderSearchParams: components["schemas"]["OrderSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageOrderSimpleVO"];
                };
            };
        };
    };
    getTraces: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                orderSn: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getOrderNumVO: {
        parameters: {
            query: {
                orderSearchParams: components["schemas"]["OrderSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageOrderNumVO"];
                };
            };
        };
    };
    queryExportOrder: {
        parameters: {
            query: {
                orderSearchParams: components["schemas"]["OrderSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    consignee: {
        parameters: {
            query: {
                memberAddressDTO: components["schemas"]["MemberAddressDTO"];
            };
            header?: never;
            path: {
                orderSn: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageOrderInfoVO"];
                };
            };
        };
    };
    updateOrderPrice: {
        parameters: {
            query: {
                price: number;
            };
            header?: never;
            path: {
                orderSn: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageOrderInfoVO"];
                };
            };
        };
    };
    page_14: {
        parameters: {
            query: {
                params: components["schemas"]["WechatOrderSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageWechatOrderVO"];
                };
            };
        };
    };
    counts: {
        parameters: {
            query: {
                params: components["schemas"]["WechatOrderSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageOrderNumVO"];
                };
            };
        };
    };
    logs: {
        parameters: {
            query?: {
                pageNumber?: number;
                pageSize?: number;
            };
            header?: never;
            path: {
                orderSn: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageWechatOrderSyncLogVO"];
                };
            };
        };
    };
    retry: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                orderSn: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageString"];
                };
            };
        };
    };
    detail_3: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                orderSn: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageOrderDetailVO"];
                };
            };
        };
    };
    cancel: {
        parameters: {
            query: {
                reason: string;
            };
            header?: never;
            path: {
                orderSn: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageOrderInfoVO"];
                };
            };
        };
    };
    payOrder: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                orderSn: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    sellerRemark: {
        parameters: {
            query: {
                sellerRemark: string;
            };
            header?: never;
            path: {
                orderSn: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_24: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageOrderLogVO"];
                };
            };
        };
    };
    getByPage_21: {
        parameters: {
            query: {
                entity: components["schemas"]["OrderLog"];
                page: components["schemas"]["PageVO"];
                searchVo: components["schemas"]["SearchVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageOrderLogVO"];
                };
            };
        };
    };
    getByPage_20: {
        parameters: {
            query: {
                order: components["schemas"]["Order"];
                page: components["schemas"]["PageVO"];
                searchVo: components["schemas"]["SearchVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPagePaymentLog"];
                };
            };
        };
    };
    getByPage_19: {
        parameters: {
            query: {
                entity: components["schemas"]["RefundLog"];
                page: components["schemas"]["PageVO"];
                searchVo: components["schemas"]["SearchVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageRefundLog"];
                };
            };
        };
    };
    get_23: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageRefundLog"];
                };
            };
        };
    };
    getByPage_7: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                type: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageAppVersionVO"];
                };
            };
        };
    };
    add_9: {
        parameters: {
            query: {
                appVersion: components["schemas"]["AppVersion"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    edit_6: {
        parameters: {
            query: {
                appVersion: components["schemas"]["AppVersion"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delete_2: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBoolean"];
                };
            };
        };
    };
    save_12: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["Article"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResultMessageArticleVO"];
                };
            };
        };
    };
    delAllByIds_9: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_18: {
        parameters: {
            query: {
                articleSearchParams: components["schemas"]["ArticleSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageArticleVO"];
                };
            };
        };
    };
    getByType: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                type: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageArticleVO"];
                };
            };
        };
    };
    updateStatus: {
        parameters: {
            query: {
                status: boolean;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    update_15: {
        parameters: {
            query: {
                article: string;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["Article"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResultMessageArticleVO"];
                };
            };
        };
    };
    updateArticle: {
        parameters: {
            query: {
                article: string;
            };
            header?: never;
            path: {
                id: string;
                type: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["Article"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResultMessageArticleVO"];
                };
            };
        };
    };
    get_22: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageArticleVO"];
                };
            };
        };
    };
    save_13: {
        parameters: {
            query: {
                articleCategory: components["schemas"]["ArticleCategory"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageArticleCategoryVO"];
                };
            };
        };
    };
    allChildren: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListArticleCategoryVO"];
                };
            };
        };
    };
    update_14: {
        parameters: {
            query: {
                articleCategory: components["schemas"]["ArticleCategory"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageArticleCategoryVO"];
                };
            };
        };
    };
    getArticleCategory: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageArticleCategoryVO"];
                };
            };
        };
    };
    deleteById: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    updateCustomWords: {
        parameters: {
            query: {
                customWords: components["schemas"]["CustomWordsVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageCustomWordsVO"];
                };
            };
        };
    };
    addCustomWords: {
        parameters: {
            query: {
                customWords: components["schemas"]["CustomWordsVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageCustomWordsVO"];
                };
            };
        };
    };
    getCustomWords: {
        parameters: {
            query: {
                pageVo: components["schemas"]["PageVO"];
                words: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageCustomWordsVO"];
                };
            };
        };
    };
    deleteCustomWords: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageString"];
                };
            };
        };
    };
    page_13: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageFeedbackVO"];
                };
            };
        };
    };
    getFeedback: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageFeedbackVO"];
                };
            };
        };
    };
    save_11: {
        parameters: {
            query: {
                logistics: components["schemas"]["Logistics"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageLogisticsVO"];
                };
            };
        };
    };
    getByPage_17: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageLogisticsVO"];
                };
            };
        };
    };
    get_9: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageLogisticsVO"];
                };
            };
        };
    };
    update_13: {
        parameters: {
            query: {
                logistics: components["schemas"]["Logistics"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageLogisticsVO"];
                };
            };
        };
    };
    delAllByIds: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByCondition_3: {
        parameters: {
            query: {
                memberMessageQueryVO: components["schemas"]["MemberMessageQueryVO"];
                pageVo: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberMessageVO"];
                };
            };
        };
    };
    getByCondition: {
        parameters: {
            query: {
                messageVO: components["schemas"]["MessageVO"];
                pageVo: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMessageItemVO"];
                };
            };
        };
    };
    sendMessage: {
        parameters: {
            query: {
                message: components["schemas"]["Message"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBoolean"];
                };
            };
        };
    };
    deleteMessage: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBoolean"];
                };
            };
        };
    };
    addPageData: {
        parameters: {
            query: {
                pageData: components["schemas"]["PageData"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessagePageDataDetailVO"];
                };
            };
        };
    };
    pageDataList: {
        parameters: {
            query: {
                pageDataDTO: components["schemas"]["PageDataDTO"];
                pageVO: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPagePageDataListVO"];
                };
            };
        };
    };
    release: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessagePageDataDetailVO"];
                };
            };
        };
    };
    remove: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    updatePageData: {
        parameters: {
            query: {
                pageData: components["schemas"]["PageData"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessagePageDataDetailVO"];
                };
            };
        };
    };
    getPageData: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessagePageDataDetailVO"];
                };
            };
        };
    };
    getByPage_6: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageSensitiveWordsVO"];
                };
            };
        };
    };
    add_8: {
        parameters: {
            query: {
                sensitiveWords: components["schemas"]["SensitiveWords"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageSensitiveWordsVO"];
                };
            };
        };
    };
    delAllByIds_8: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_8: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageSensitiveWordsVO"];
                };
            };
        };
    };
    edit_5: {
        parameters: {
            query: {
                sensitiveWords: components["schemas"]["SensitiveWords"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageSensitiveWordsVO"];
                };
            };
        };
    };
    getByCondition_2: {
        parameters: {
            query: {
                pageVo: components["schemas"]["PageVO"];
                storeMessageQueryVO: components["schemas"]["StoreMessageQueryVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageStoreMessageVO"];
                };
            };
        };
    };
    getByPage_5: {
        parameters: {
            query: {
                entity: components["schemas"]["VerificationSource"];
                page: components["schemas"]["PageVO"];
                searchVo: components["schemas"]["SearchVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageVerificationSourceVO"];
                };
            };
        };
    };
    save_10: {
        parameters: {
            query: {
                "undefined": string;
                verificationSource: components["schemas"]["VerificationSource"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageVerificationSourceVO"];
                };
            };
        };
    };
    delAllByIds_7: {
        parameters: {
            query: {
                "undefined": string;
            };
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_7: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageVerificationSourceVO"];
                };
            };
        };
    };
    update_12: {
        parameters: {
            query: {
                verificationSource: components["schemas"]["VerificationSource"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageVerificationSourceVO"];
                };
            };
        };
    };
    getByPage: {
        parameters: {
            query: {
                memberSearchVO: components["schemas"]["MemberSearchVO"];
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberVO"];
                };
            };
        };
    };
    update_11: {
        parameters: {
            query: {
                managerMemberEditDTO: components["schemas"]["ManagerMemberEditDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberVO"];
                };
            };
        };
    };
    save: {
        parameters: {
            query: {
                member: components["schemas"]["MemberAddDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberVO"];
                };
            };
        };
    };
    getByPage_16: {
        parameters: {
            query: {
                memberSearchVO: components["schemas"]["MemberSearchVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageLong"];
                };
            };
        };
    };
    getRecyclePage: {
        parameters: {
            query: {
                mobile?: string;
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberVO"];
                };
            };
        };
    };
    purgeRecycleMember: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    restoreRecycleMember: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    updateMemberPoint: {
        parameters: {
            query: {
                memberId: string;
                point: number;
                type: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    updateMemberStatus: {
        parameters: {
            query: {
                disabled: boolean;
                memberIds: string[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_21: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberVO"];
                };
            };
        };
    };
    edit_4: {
        parameters: {
            query: {
                adminUser: components["schemas"]["AdminUser"];
                roles?: string[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    editOwner: {
        parameters: {
            query: {
                adminUser: components["schemas"]["AdminUser"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    editPassword: {
        parameters: {
            query: {
                newPassword: string;
                password: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    disable_1: {
        parameters: {
            query: {
                status: boolean;
            };
            header?: never;
            path: {
                userId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByCondition_1: {
        parameters: {
            query: {
                pageVo: components["schemas"]["PageVO"];
                searchVo: components["schemas"]["SearchVO"];
                user: components["schemas"]["AdminUserDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageAdminUserVO"];
                };
            };
        };
    };
    getUserInfo: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageAdminUserVO"];
                };
            };
        };
    };
    login: {
        parameters: {
            query: {
                password: string;
                username: string;
            };
            header: {
                uuid: string;
            };
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageToken"];
                };
            };
        };
    };
    logout: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    refreshToken: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                refreshToken: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    register: {
        parameters: {
            query: {
                adminUser: components["schemas"]["AdminUserDTO"];
                roles?: string[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    resetPassword: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delAllByIds_6: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    goods_1: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListGoodsSkuVO"];
                };
            };
        };
    };
    preview: {
        parameters: {
            query?: {
                memberId?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["PaymentSuccessSetting"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListGoodsSkuVO"];
                };
            };
        };
    };
    getByPage_4: {
        parameters: {
            query: {
                entity: components["schemas"]["Department"];
                searchVo: components["schemas"]["SearchVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListDepartmentVO"];
                };
            };
        };
    };
    save_9: {
        parameters: {
            query: {
                department: components["schemas"]["Department"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDepartmentVO"];
                };
            };
        };
    };
    delAllByIds_5: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_6: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDepartmentVO"];
                };
            };
        };
    };
    update_10: {
        parameters: {
            query: {
                department: components["schemas"]["Department"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDepartmentVO"];
                };
            };
        };
    };
    get_5: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                departmentId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListDepartmentRoleVO"];
                };
            };
        };
    };
    update_9: {
        parameters: {
            query: {
                departmentRole: string;
            };
            header?: never;
            path: {
                departmentId: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DepartmentRole"][];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    searchPermissionList_1: {
        parameters: {
            query: {
                searchParams: components["schemas"]["MenuSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListMenuVO"];
                };
            };
        };
    };
    add_7: {
        parameters: {
            query: {
                menu: components["schemas"]["Menu"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMenuVO"];
                };
            };
        };
    };
    memberMenu: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListMenuVO"];
                };
            };
        };
    };
    getAllMenuList_1: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListMenuVO"];
                };
            };
        };
    };
    delByIds_3: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    edit_3: {
        parameters: {
            query: {
                menu: components["schemas"]["Menu"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMenuVO"];
                };
            };
        };
    };
    add_5: {
        parameters: {
            query: {
                pageVo: components["schemas"]["PageVO"];
                role: components["schemas"]["Role"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageRoleVO"];
                };
            };
        };
    };
    add_6: {
        parameters: {
            query: {
                role: components["schemas"]["Role"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageRoleVO"];
                };
            };
        };
    };
    delByIds_2: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    edit_2: {
        parameters: {
            query: {
                role: components["schemas"]["Role"];
            };
            header?: never;
            path: {
                roleId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageRoleVO"];
                };
            };
        };
    };
    get_12: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                roleId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListRoleMenuVO"];
                };
            };
        };
    };
    save_8: {
        parameters: {
            query?: {
                roleMenus?: string;
            };
            header?: never;
            path: {
                roleId: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["RoleMenu"][];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    searchPermissionList: {
        parameters: {
            query: {
                searchParams: components["schemas"]["MenuSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListStoreMenuVO"];
                };
            };
        };
    };
    add_4: {
        parameters: {
            query: {
                menu: components["schemas"]["StoreMenu"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageStoreMenuVO"];
                };
            };
        };
    };
    getAllMenuList: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListStoreMenuVO"];
                };
            };
        };
    };
    delByIds_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    edit_1: {
        parameters: {
            query: {
                menu: components["schemas"]["StoreMenu"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageStoreMenuVO"];
                };
            };
        };
    };
    get_4: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                userId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageUserRoleVO"];
                };
            };
        };
    };
    update_8: {
        parameters: {
            query: {
                userRole: components["schemas"]["UserRole"][];
            };
            header?: never;
            path: {
                userId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    page_12: {
        parameters: {
            query: {
                endDate?: string;
                page: components["schemas"]["PageVO"];
                startDate?: string;
                status?: string;
                storeId?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageDamageReportVO"];
                };
            };
        };
    };
    get_20: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDamageReportVO"];
                };
            };
        };
    };
    items_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListDamageReportItemVO"];
                };
            };
        };
    };
    page_11: {
        parameters: {
            query: {
                params: components["schemas"]["ProcurementInboundSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageProcurementInboundVO"];
                };
            };
        };
    };
    detail_2: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageProcurementInboundVO"];
                };
            };
        };
    };
    items: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListProcurementInboundItemVO"];
                };
            };
        };
    };
    page_10: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageInventoryCountVO"];
                };
            };
        };
    };
    get_19: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageInventoryCountVO"];
                };
            };
        };
    };
    download: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListInventoryCountItemVO"];
                };
            };
        };
    };
    export_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    itemsPage: {
        parameters: {
            query: {
                goodsName?: string;
                pageVO: components["schemas"]["PageVO"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageInventoryCountItemVO"];
                };
            };
        };
    };
    page_9: {
        parameters: {
            query: {
                params: components["schemas"]["ProcurementOrderSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageProcurementOrderVO"];
                };
            };
        };
    };
    detail_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageProcurementOrderVO"];
                };
            };
        };
    };
    page_1: {
        parameters: {
            query: {
                category?: string;
                pageVO: components["schemas"]["PageVO"];
                reason?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageStockReasonVO"];
                };
            };
        };
    };
    update_7: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["StockReason"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBoolean"];
                };
            };
        };
    };
    add_2: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["StockReason"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageStockReasonVO"];
                };
            };
        };
    };
    delete_8: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBoolean"];
                };
            };
        };
    };
    getBargainActivityPage: {
        parameters: {
            query: {
                bargainParams: components["schemas"]["BargainActivityGoodsParams"];
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageBargainActivityGoodsDTO"];
                };
            };
        };
    };
    updatePointsGoods_1: {
        parameters: {
            query: {
                bargainActivityGoodsDTO: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["BargainActivityGoodsDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    add_1: {
        parameters: {
            query: {
                bargainActivityGoodsOperationDTO: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["BargainActivityGoodsOperationDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delete_7: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getPointsGoodsDetail_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getCouponList: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                queryParam: components["schemas"]["CouponSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageCouponVO"];
                };
            };
        };
    };
    updateCoupon: {
        parameters: {
            query: {
                couponVO: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["CouponVO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResultMessageCouponVO"];
                };
            };
        };
    };
    addCoupon: {
        parameters: {
            query: {
                couponVO: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["CouponVO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResultMessageCouponVO"];
                };
            };
        };
    };
    cancellation: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_15: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberCouponVO"];
                };
            };
        };
    };
    getReceiveByPage: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                searchParams: components["schemas"]["MemberCouponSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberCouponVO"];
                };
            };
        };
    };
    updateCouponStatus_1: {
        parameters: {
            query: {
                couponIds: string;
                endTime: number;
                startTime: number;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getCoupon: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                couponId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageCouponVO"];
                };
            };
        };
    };
    delAllByIds_4: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getCouponActivityPage: {
        parameters: {
            query: {
                couponActivity: components["schemas"]["CouponActivity"];
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageCouponActivityVO"];
                };
            };
        };
    };
    addCouponActivity: {
        parameters: {
            query: {
                couponActivityDTO: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: {
            content: {
                "application/json": components["schemas"]["CouponActivityDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageCouponActivityDTO"];
                };
            };
        };
    };
    getCouponPackageQrCode: {
        parameters: {
            query?: {
                h5BaseUrl?: string;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageCouponPackageQrCodeVO"];
                };
            };
        };
    };
    getCouponActivity: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                couponActivityId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageCouponActivityVO"];
                };
            };
        };
    };
    updateStatus_3: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getCouponList_1: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                searchParams: components["schemas"]["FullDiscountSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageFullDiscountVO"];
                };
            };
        };
    };
    updateCouponStatus: {
        parameters: {
            query: {
                endTime: number;
                promotionStatus: string;
                startTime: number;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getCouponDetail: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageFullDiscountVO"];
                };
            };
        };
    };
    pageActivity: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                params: components["schemas"]["GiftCardCashActivitySearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageGiftCardCashActivityVO"];
                };
            };
        };
    };
    saveActivity: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["GiftCardCashActivityDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageString"];
                };
            };
        };
    };
    batchCreate: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                activityId: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["GiftCardCashBatchCreateDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageString"];
                };
            };
        };
    };
    issueImportByActivity: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                activityId: string;
            };
            cookie?: never;
        };
        requestBody?: {
            content: {
                "multipart/form-data": {
                    /** Format: binary */
                    file: string;
                };
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageString"];
                };
            };
        };
    };
    getActivity: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageGiftCardCashActivityVO"];
                };
            };
        };
    };
    updateActivity: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["GiftCardCashActivityDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    deleteActivity: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    pageCreateBatch: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                params: components["schemas"]["GiftCardCashCreateBatchSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageGiftCardCashCreateBatchVO"];
                };
            };
        };
    };
    exportCreateBatch: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                createBatchId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    pageCredential: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                params: components["schemas"]["GiftCardCashCredentialSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageGiftCardCashCredentialVO"];
                };
            };
        };
    };
    downloadIssueTemplate: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    pageIssueBatch: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                params: components["schemas"]["GiftCardCashIssueBatchSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageGiftCardCashIssueBatchVO"];
                };
            };
        };
    };
    pageUsageRecord: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                params: components["schemas"]["GiftCardUsageRecordSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageGiftCardUsageRecordVO"];
                };
            };
        };
    };
    getGroupBuyByPage: {
        parameters: {
            query: {
                pageVo: components["schemas"]["PageVO"];
                queryParam: components["schemas"]["GroupBuySearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageGroupBuyVO"];
                };
            };
        };
    };
    getGroupBuyGoodsByPage: {
        parameters: {
            query: {
                pageVo: components["schemas"]["PageVO"];
            };
            header?: never;
            path: {
                groupBuyId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPagePromotionGoodsDTO"];
                };
            };
        };
    };
    openGroupBuy: {
        parameters: {
            query: {
                endTime: number;
                startTime: number;
            };
            header?: never;
            path: {
                groupBuyIds: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageString"];
                };
            };
        };
    };
    get_18: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageGroupBuyVO"];
                };
            };
        };
    };
    activities: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    configure: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["LotteryActivity"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    records: {
        parameters: {
            query: {
                activityId?: string;
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    status_1: {
        parameters: {
            query: {
                enabled: boolean;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getPointsGoodsPage: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                searchParams: components["schemas"]["PointsGoodsSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPagePointsGoodsVO"];
                };
            };
        };
    };
    updatePointsGoods: {
        parameters: {
            query: {
                pointsGoods: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["PointsGoodsVO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    addPointsGoods: {
        parameters: {
            query: {
                pointsGoodsList: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["PointsGoods"][];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    updatePointsGoodsStatus: {
        parameters: {
            query: {
                endTime: number;
                startTime: number;
            };
            header?: never;
            path: {
                ids: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delete_6: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getPointsGoodsDetail: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    page: {
        parameters: {
            query: {
                name: string;
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPagePointsGoodsCategoryVO"];
                };
            };
        };
    };
    update_6: {
        parameters: {
            query: {
                pointsGoodsCategory: components["schemas"]["PointsGoodsCategoryVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    add: {
        parameters: {
            query: {
                pointsGoodsCategory: components["schemas"]["PointsGoodsCategoryVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getById_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delete_5: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getCurrentPromotion: {
        parameters: {
            query: {
                promotionId: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMapStringListPromotionGoodsDTO"];
                };
            };
        };
    };
    getPromotionGoods: {
        parameters: {
            query: {
                page: string;
                pageVO: components["schemas"]["PageVO"];
                promotionType: string;
            };
            header?: never;
            path: {
                promotionId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPagePromotionGoodsDTO"];
                };
            };
        };
    };
    getAll: {
        parameters: {
            query: {
                pageVo: components["schemas"]["PageVO"];
                param: components["schemas"]["SeckillSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageSeckillVO"];
                };
            };
        };
    };
    updateSeckill: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["SeckillVO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResultMessageSeckillVO"];
                };
            };
        };
    };
    getSeckillApply: {
        parameters: {
            query: {
                pageVo: components["schemas"]["PageVO"];
                param: components["schemas"]["SeckillSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageSeckillApplyVO"];
                };
            };
        };
    };
    deleteSeckillApply: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
                seckillId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageString"];
                };
            };
        };
    };
    addSeckill: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    updateSeckillStatus: {
        parameters: {
            query: {
                endTime: number;
                startTime: number;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_17: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageSeckillVO"];
                };
            };
        };
    };
    deleteSeckill: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delAll: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getAllByPage: {
        parameters: {
            query: {
                operatorName: string;
                pageVo: components["schemas"]["PageVO"];
                searchKey: string;
                searchVo: components["schemas"]["SearchVO"];
                type?: number;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delByIds: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    updateNotice: {
        parameters: {
            query: {
                content: string;
                id: string;
                status?: string;
                title?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBoolean"];
                };
            };
        };
    };
    page_8: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
                type: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMessageTemplateAggregateDTO"];
                };
            };
        };
    };
    updateSms: {
        parameters: {
            query: {
                id: string;
                smsTemplateCode: string;
                status?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBoolean"];
                };
            };
        };
    };
    updateSwitch: {
        parameters: {
            query: {
                channel: string;
                id: string;
                status: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBoolean"];
                };
            };
        };
    };
    updateWechatMp: {
        parameters: {
            query: {
                code: string;
                enable?: boolean;
                id: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBoolean"];
                };
            };
        };
    };
    updateWechatOa: {
        parameters: {
            query: {
                code: string;
                enable?: boolean;
                id: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBoolean"];
                };
            };
        };
    };
    getPage_1: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
                type: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageNoticeMessageVO"];
                };
            };
        };
    };
    get_3: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageNoticeMessageDetailDTO"];
                };
            };
        };
    };
    updateNoticeTemplate: {
        parameters: {
            query: {
                noticeContent: string;
                noticeTitle: string;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageNoticeMessageVO"];
                };
            };
        };
    };
    emailStatus: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
                status: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageNoticeMessageVO"];
                };
            };
        };
    };
    status: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
                status: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageNoticeMessageVO"];
                };
            };
        };
    };
    getItem: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListRegionVO"];
                };
            };
        };
    };
    save_7: {
        parameters: {
            query: {
                region: components["schemas"]["Region"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageRegionVO"];
                };
            };
        };
    };
    synchronizationData: {
        parameters: {
            query: {
                url: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    delAllByIds_3: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_2: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageRegionVO"];
                };
            };
        };
    };
    update_5: {
        parameters: {
            query: {
                region: components["schemas"]["Region"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageRegionVO"];
                };
            };
        };
    };
    settingGet: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                key: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    saveConfig: {
        parameters: {
            query: {
                configValue: string;
            };
            header?: never;
            path: {
                key: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": string;
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    paymentForm: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessagePaymentSupportForm"];
                };
            };
        };
    };
    list: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListTimedTaskVO"];
                };
            };
        };
    };
    update_4: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["TimedTaskUpdateDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    trigger: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                taskId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    balanceDistribution: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListDepositBucketVO"];
                };
            };
        };
    };
    rechargeAmountDistribution: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListDepositBucketVO"];
                };
            };
        };
    };
    rechargeTimesDistribution: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListDepositBucketVO"];
                };
            };
        };
    };
    overview_5: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionOverviewVO"];
                };
            };
        };
    };
    topDistributors: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListDistributionRankVO"];
                };
            };
        };
    };
    topGoods: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListDistributionRankVO"];
                };
            };
        };
    };
    behavior: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                params: components["schemas"]["DistributionStatisticsQueryParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageDistributionBehaviorDataVO"];
                };
            };
        };
    };
    goods: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                params: components["schemas"]["DistributionStatisticsQueryParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageDistributionGoodsDataVO"];
                };
            };
        };
    };
    overview_6: {
        parameters: {
            query: {
                params: components["schemas"]["DistributionStatisticsQueryParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionOverviewV2VO"];
                };
            };
        };
    };
    getByPage_14: {
        parameters: {
            query: {
                goodsStatisticsQueryParam: components["schemas"]["GoodsStatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListGoodsStatisticsDataVO"];
                };
            };
        };
    };
    getCategoryByPage: {
        parameters: {
            query: {
                goodsStatisticsQueryParam: components["schemas"]["GoodsStatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListCategoryStatisticsDataVO"];
                };
            };
        };
    };
    overview_4: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageGoodsOverviewVO"];
                };
            };
        };
    };
    refundRank: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListGoodsRankVO"];
                };
            };
        };
    };
    salesRank: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListGoodsRankVO"];
                };
            };
        };
    };
    index: {
        parameters: {
            query: {
                statisticsQueryParam: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIndexStatisticsVO"];
                };
            };
        };
    };
    goodsStatistics: {
        parameters: {
            query: {
                goodsStatisticsQueryParam: components["schemas"]["GoodsStatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListGoodsStatisticsDataVO"];
                };
            };
        };
    };
    notice: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIndexNoticeVO"];
                };
            };
        };
    };
    storeStatistics: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListStoreStatisticsDataVO"];
                };
            };
        };
    };
    trend: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListDataTrendVO"];
                };
            };
        };
    };
    overview_3: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMarketingOverviewVO"];
                };
            };
        };
    };
    getByList: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListMemberStatisticsDataVO"];
                };
            };
        };
    };
    analysis: {
        parameters: {
            query: {
                param: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberAnalysisVO"];
                };
            };
        };
    };
    genderDistribution: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListMemberGenderDistributionVO"];
                };
            };
        };
    };
    regionDistribution: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListMemberRegionDistributionVO"];
                };
            };
        };
    };
    overview_2: {
        parameters: {
            query: {
                param: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberOverviewVO"];
                };
            };
        };
    };
    newMemberTrend: {
        parameters: {
            query: {
                param: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListMemberNewTrendVO"];
                };
            };
        };
    };
    statisticsChart: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListOrderStatisticsDataVO"];
                };
            };
        };
    };
    order: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageOrderSimpleVO"];
                };
            };
        };
    };
    overview_1: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageOrderOverviewVO"];
                };
            };
        };
    };
    refund_1: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageAfterSaleVO"];
                };
            };
        };
    };
    tradeTrend: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListTradeTrendVO"];
                };
            };
        };
    };
    overViewDataVO: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageOverViewDataVO"];
                };
            };
        };
    };
    businessCompositionDataVO: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBusinessCompositionDataVO"];
                };
            };
        };
    };
    sourceDataVOList: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListSourceDataVO"];
                };
            };
        };
    };
    overview: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessagePointsAnalysisVO"];
                };
            };
        };
    };
    distribution: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListPointsDistributionVO"];
                };
            };
        };
    };
    identityStat: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListPointsIdentityStatVO"];
                };
            };
        };
    };
    sourceDistribution: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListPointsSourceDistributionVO"];
                };
            };
        };
    };
    getByPage_13: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageRefundOrderStatisticsDataVO"];
                };
            };
        };
    };
    getPrice: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    goodsComparison: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
                param: components["schemas"]["SalesReportQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageGoodsComparisonReportVO"];
                };
            };
        };
    };
    exportGoodsComparison: {
        parameters: {
            query: {
                param: components["schemas"]["SalesReportQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    goodsSalesSummary: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
                param: components["schemas"]["SalesReportQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageGoodsSalesSummaryReportVO"];
                };
            };
        };
    };
    exportGoodsSalesSummary: {
        parameters: {
            query: {
                param: components["schemas"]["SalesReportQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    salesOrderDetail: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
                param: components["schemas"]["SalesReportQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageSalesOrderDetailReportVO"];
                };
            };
        };
    };
    exportSalesOrderDetail: {
        parameters: {
            query: {
                param: components["schemas"]["SalesReportQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    storePerformance: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
                param: components["schemas"]["SalesReportQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageStorePerformanceReportVO"];
                };
            };
        };
    };
    exportStorePerformance: {
        parameters: {
            query: {
                param: components["schemas"]["SalesReportQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    getByPage_12: {
        parameters: {
            query: {
                queryParam: components["schemas"]["StatisticsQueryParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListPlatformViewVO"];
                };
            };
        };
    };
    currentNumberPeopleOnline: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageLong"];
                };
            };
        };
    };
    memberDistribution: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListMemberDistributionVO"];
                };
            };
        };
    };
    history: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListOnlineMemberVO"];
                };
            };
        };
    };
    getByPage_11: {
        parameters: {
            query: {
                entity: components["schemas"]["StoreSearchParams"];
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageStoreVO"];
                };
            };
        };
    };
    add_3: {
        parameters: {
            query: {
                adminStoreApplyDTO: components["schemas"]["AdminStoreApplyDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageStoreVO"];
                };
            };
        };
    };
    getAll_1: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListStoreVO"];
                };
            };
        };
    };
    audit: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
                passed: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    clerkPage: {
        parameters: {
            query: {
                clerkQueryDTO: components["schemas"]["ClerkQueryDTO"];
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path: {
                storeId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageClerkVO"];
                };
            };
        };
    };
    disable: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    edit: {
        parameters: {
            query: {
                storeEditDTO: components["schemas"]["StoreEditDTO"];
                storeId: string;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageStoreVO"];
                };
            };
        };
    };
    enable: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    detail: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                storeId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageStoreDetailVO"];
                };
            };
        };
    };
    firstCategory: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                storeId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListStoreManagementCategoryVO"];
                };
            };
        };
    };
    storeToClerk: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByMemberId: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                memberId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageStoreVO"];
                };
            };
        };
    };
    getPage: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
                searchParams: components["schemas"]["ReceiptSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageOrderReceiptDTO"];
                };
            };
        };
    };
    getByPage_10: {
        parameters: {
            query: {
                depositQueryVO: components["schemas"]["DepositQueryVO"];
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageWalletLogVO"];
                };
            };
        };
    };
    getByPage_9: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                rechargeQueryVO: components["schemas"]["RechargeQueryVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageRechargeVO"];
                };
            };
        };
    };
    get_16: {
        parameters: {
            query: {
                memberId: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberWalletVO"];
                };
            };
        };
    };
    increase: {
        parameters: {
            query: {
                memberId: string;
                rechargeMoney: number;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_3: {
        parameters: {
            query: {
                memberWithdrawApplyQueryVO: components["schemas"]["MemberWithdrawApplyQueryVO"];
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageMemberWithdrawApplyVO"];
                };
            };
        };
    };
    audit_4: {
        parameters: {
            query: {
                applyId: string;
                remark: string;
                result: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBoolean"];
                };
            };
        };
    };
    getByPage_2: {
        parameters: {
            query: {
                entity: components["schemas"]["WechatMPMessage"];
                page: components["schemas"]["PageVO"];
                searchVo: components["schemas"]["SearchVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageWechatMPMessageVO"];
                };
            };
        };
    };
    save_6: {
        parameters: {
            query: {
                wechatMPMessage: components["schemas"]["WechatMPMessage"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageWechatMPMessageVO"];
                };
            };
        };
    };
    init_1: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delAllByIds_2: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageWechatMPMessageVO"];
                };
            };
        };
    };
    update_3: {
        parameters: {
            query: {
                wechatMPMessage: components["schemas"]["WechatMPMessage"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageWechatMPMessageVO"];
                };
            };
        };
    };
    getByPage_1: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageWechatMessageVO"];
                };
            };
        };
    };
    save_5: {
        parameters: {
            query: {
                wechatMessage: components["schemas"]["WechatMessage"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageWechatMessageVO"];
                };
            };
        };
    };
    init: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delAllByIds_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                ids: string[];
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageWechatMessageVO"];
                };
            };
        };
    };
    update_2: {
        parameters: {
            query: {
                wechatMessage: components["schemas"]["WechatMessage"];
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageWechatMessageVO"];
                };
            };
        };
    };
    page_7: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                status: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageWxChannelCategoryVO"];
                };
            };
        };
    };
    submit: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["WxChannelCategorySubmitDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    third: {
        parameters: {
            query?: {
                forceRefresh?: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListWxChannelsCategoryDTO"];
                };
            };
        };
    };
    update_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["WxChannelCategory"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageWxChannelCategoryVO"];
                };
            };
        };
    };
    delete_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    page_6: {
        parameters: {
            query: {
                goodsName?: string;
                params: components["schemas"]["WxChannelGoodsSearchParams"];
                status?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageWxChannelGoodsVO"];
                };
            };
        };
    };
    update: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["WxChannelGoods"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageWxChannelGoodsVO"];
                };
            };
        };
    };
    delete: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    page_5: {
        parameters: {
            query: {
                channelOrderSn?: string;
                endTime?: string;
                goodsName?: string;
                memberNickName?: string;
                params: components["schemas"]["WxChannelOrderSearchParams"];
                scene?: string;
                startTime?: string;
                status?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageWxChannelOrderVO"];
                };
            };
        };
    };
    get_15: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageWxChannelOrderVO"];
                };
            };
        };
    };
    daily: {
        parameters: {
            query: {
                endTime: number;
                startTime: number;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListWxChannelOverviewDailyVO"];
                };
            };
        };
    };
    export: {
        parameters: {
            query: {
                endTime: number;
                startTime: number;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    summary: {
        parameters: {
            query: {
                endTime: number;
                startTime: number;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageWxChannelOverviewSummaryVO"];
                };
            };
        };
    };
    page_4: {
        parameters: {
            query: {
                channelOrderSn?: string;
                channelRefundSn?: string;
                endTime?: string;
                goodsName?: string;
                memberNickName?: string;
                params: components["schemas"]["WxChannelRefundSearchParams"];
                scene?: string;
                startTime?: string;
                status?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageWxChannelRefundVO"];
                };
            };
        };
    };
    get_14: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageWxChannelRefundVO"];
                };
            };
        };
    };
    get_11: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageWxChannelsSetting"];
                };
            };
        };
    };
    save_4: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["WxChannelsSetting"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
}
