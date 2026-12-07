/**
 * 本文件由 scripts/gen-api-contracts.mjs 从 docs/openapi/*.json 生成，不要手改。
 *
 * 重新生成：pnpm api:types
 * 校验最新：pnpm api:types:check（CI 会跑）
 */

export interface paths {
    "/store/appointment/calendar": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["calendarMonth"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/calendar/day": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["calendarDay"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/config": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["listConfig"];
        put?: never;
        post: operations["saveConfig"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/goods-ext": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["saveGoodsExt"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/goods-ext/{goodsId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getGoodsExt"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/service-staff": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["pageStaff_1"];
        put?: never;
        post: operations["saveStaff_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/service-staff/enabled": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["listEnabledStaff"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/service-staff/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["deleteStaff_1"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/settings/in-store": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getInStoreSettings"];
        put: operations["saveInStoreSettings"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/settings/on-site": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getOnSiteSettings"];
        put: operations["saveOnSiteSettings"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/staff": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["pageStaff"];
        put?: never;
        post: operations["saveStaff"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/staff/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["deleteStaff"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/system-forms": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["pageSystemForms"];
        put?: never;
        post: operations["saveSystemForm"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/system-forms/enabled": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["listEnabledSystemForms"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/system-forms/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSystemForm"];
        put?: never;
        post?: never;
        delete: operations["deleteSystemForm"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/verification/order-by-sn/{orderSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getVerificationByOrderSn"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/verification/order/{code}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getOrderByVerificationCode_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/verification/verify": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["verifyCode"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/work-orders": {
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
    "/store/appointment/work-orders/status-counts": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["workOrderStatusCounts"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/work-orders/{id}/claim": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["claimWorkOrder"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/work-orders/{id}/end-service": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["endService"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/appointment/work-orders/{id}/reassign": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["reassignWorkOrder"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/broadcast/commodity": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_6"];
        put?: never;
        post: operations["addCommodity"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/broadcast/commodity/{goodsId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delete_2"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/broadcast/studio": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_5"];
        put?: never;
        post: operations["add_6"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/broadcast/studio/deleteInRoom/{roomId}/{liveGoodsId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["deleteInRoom"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/broadcast/studio/edit": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["edit_8"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/broadcast/studio/push/{roomId}/{liveGoodsId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["push"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/broadcast/studio/studioInfo/{studioId}": {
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
    "/store/clerk": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_4"];
        put?: never;
        post: operations["add_5"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/clerk/delByIds/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["deleteClerk"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/clerk/enable/{clerkId}": {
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
    "/store/clerk/resetPassword/{ids}": {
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
    "/store/clerk/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_5"];
        put: operations["edit_7"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/clerk/{mobile}/check": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["check"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/common/IM": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getUrl_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/common/file": {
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
    "/store/common/file/delete/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delete_1"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/common/file/rename": {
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
    "/store/common/fileDirectory": {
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
    "/store/common/fileDirectory/{id}": {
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
    "/store/common/region/allCity": {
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
    "/store/common/region/item/{id}": {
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
    "/store/common/region/name": {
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
    "/store/common/region/region": {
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
    "/store/common/site": {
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
    "/store/common/site/theme": {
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
    "/store/common/slider/{verificationEnums}": {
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
    "/store/common/sms/{verificationEnums}/{mobile}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSmsCode"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/common/upload/file": {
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
    "/store/department": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage"];
        put?: never;
        post: operations["save_2"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/department/{ids}": {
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
    "/store/department/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_4"];
        put: operations["update_4"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/departmentRole/{departmentId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_3"];
        put: operations["update_3"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/distribution/goods": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["distributionGoods"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/distribution/goods/cancel/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["cancel_4"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/distribution/goods/checked/batch": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["distributionBatchCheckGoods"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/distribution/goods/checked/{skuId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["distributionCheckGoods"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/distribution/goods/{id}/commission": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateCommission"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/distribution/order": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["distributionOrder"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/finance/bill-list/export": {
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
    "/store/finance/report/store-summary": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["storeSummary"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/finance/report/store-summary/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportStoreSummary"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/finance/store-flow/export": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["exportStoreFlow"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/card-key/add": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["add_4"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/card-key/export": {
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
    "/store/goods/card-key/import": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["importCardKeys"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/card-key/import/template": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["downloadImportTemplate"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/card-key/list": {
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
    "/store/goods/card-key/stats/{skuId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["stats"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/card-key/void/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["voidCard"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/category/all": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getListAll"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/category/{categoryId}/brands": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["queryBrands"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/categoryParameters/{category_id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCategoryParam"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/goods/batch/update/alert/stocks": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["batchUpdateAlertQuantity"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/goods/create": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["save_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/goods/delete": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["deleteGoods"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/goods/downloadStockTemplate": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["downloadStockTemplate"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/goods/freight": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["freight"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/goods/get/{id}": {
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
    "/store/goods/goods/goodsNumber": {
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
    "/store/goods/goods/importStockExcel": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["importStockExcel"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/goods/list": {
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
    "/store/goods/goods/list/stock": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getWarningStockByPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/goods/queryExportStock": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["queryExportStock"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/goods/schedule/market": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["scheduleMarket"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/goods/schedule/market/{goodsId}": {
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
    "/store/goods/goods/sku/list": {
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
    "/store/goods/goods/sku/{goodsId}/list": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSkuByList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/goods/sku/{goodsId}/{skuId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSku"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/goods/under": {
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
    "/store/goods/goods/up": {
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
    "/store/goods/goods/update/alert/stocks": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateAlertQuantity"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/goods/update/stocks": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateStocks"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/goods/update/{goodsId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["update_2"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/goodsUnit": {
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
    "/store/goods/import/downLoad": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["download_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/import/downLoad/v2": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["downloadV2"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/import/import": {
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
    "/store/goods/import/import/v2": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["importGoodsV2"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/label": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["list_1"];
        put: operations["edit_6"];
        post: operations["add"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/label/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getStoreGoodsLabel"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/goods/label/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delete"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/member/evaluation": {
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
    "/store/member/evaluation/get/{id}": {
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
    "/store/member/evaluation/reply/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["reply"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/member/footprint": {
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
    "/store/member/storeAddress": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_7"];
        put?: never;
        post: operations["add_3"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/member/storeAddress/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_2"];
        put: operations["edit_5"];
        post?: never;
        delete: operations["delByIds"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/member/user": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getStoreInfo"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/member/user/info": {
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
    "/store/menu/memberMenu": {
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
    "/store/menu/tree": {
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
    "/store/message/storeMessage": {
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
    "/store/message/storeMessage/all": {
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
    "/store/message/storeMessage/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["disabled"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/message/storeMessage/{id}/delete": {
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
    "/store/message/storeMessage/{id}/read": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["readMessage"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/message/storeMessage/{id}/reduction": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["reductionMessage"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/afterSale/afterSaleNumVO": {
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
    "/store/order/afterSale/confirm/{afterSaleSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["confirm"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/afterSale/exportAfterSaleOrder": {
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
    "/store/order/afterSale/getDeliveryTraces/{sn}": {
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
    "/store/order/afterSale/getStoreAfterSaleAddress/{sn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getStoreAfterSaleAddress_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/afterSale/page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_8"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/afterSale/review/{afterSaleSn}": {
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
    "/store/order/afterSale/{sn}": {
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
    "/store/order/bill/check/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["examine"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/bill/downLoad/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["downLoadDeliverExcel_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/bill/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_17"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/bill/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_7"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/bill/{id}/getDistributionFlow": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getDistributionFlow"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/bill/{id}/getStoreFlow": {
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
    "/store/order/complain": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_1"];
        put: operations["update_1"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/complain/appeal": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["appeal"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/complain/communication": {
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
    "/store/order/complain/status": {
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
    "/store/order/complain/{id}": {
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
    "/store/order/order": {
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
    "/store/order/order/batchDeliver": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["batchDeliver"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/order/downLoadDeliverExcel": {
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
    "/store/order/order/getOrderByVerificationCode/{verificationCode}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getOrderByVerificationCode"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/order/getPackage/{orderSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getPackage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/order/getTraces/{orderSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getTraces"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/order/getTracesList/{orderSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getTracesList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/order/orderNum": {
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
    "/store/order/order/queryExportOrder": {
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
    "/store/order/order/take/{orderSn}/{verificationCode}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["take"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/order/update/{orderSn}/consignee": {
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
    "/store/order/order/update/{orderSn}/price": {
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
    "/store/order/order/verification/confirm": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["confirmVerification"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/order/verification/preview": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["previewVerification"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/order/verification/records": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["verificationRecords"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/order/{orderSn}": {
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
    "/store/order/order/{orderSn}/cancel": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["cancel_2"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/order/{orderSn}/createElectronicsFaceSheet": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["createElectronicsFaceSheet"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/order/{orderSn}/fulfill": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["fulfill"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/order/{orderSn}/sellerRemark": {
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
    "/store/order/order/{orderSn}/shunfeng/delivery": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["shunFengDelivery"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/order/orderLog/{orderSn}": {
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
    "/store/other/article/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_6"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/other/article/{id}": {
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
    "/store/other/logistics": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_13"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/other/logistics/getChecked": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getChecked"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/other/logistics/getCheckedFaceSheet": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCheckedFaceSheet"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/other/logistics/setting": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getUrl"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/other/logistics/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["cancel_3"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/other/logistics/{logisticsId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["checked"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/other/logistics/{logisticsId}/getStoreLogistics": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getStoreLogistics"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/other/logistics/{logisticsId}/updateStoreLogistics": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateStoreLogistics"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/passport/login/logout": {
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
    "/store/passport/login/modifyPass": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["modifyPass"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/passport/login/refresh/{refreshToken}": {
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
    "/store/passport/login/resetByMobile": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["resetByMobile_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/passport/login/resetPassword": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["resetByMobile"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/passport/login/smsLogin": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["smsLogin"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/passport/login/userLogin": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["userLogin"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/procurement/damage-report": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["create_4"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/procurement/damage-report/page": {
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
    "/store/procurement/damage-report/status-count": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["statusCount_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/procurement/damage-report/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_12"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/procurement/damage-report/{id}/approve": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["approve"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/procurement/damage-report/{id}/cancel": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["cancel_1"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/procurement/damage-report/{id}/complete": {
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
    "/store/procurement/damage-report/{id}/items": {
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
    "/store/procurement/damage-report/{id}/reject": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["reject"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/procurement/damage-report/{id}/submit": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["submit_2"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/procurement/inbound": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_3"];
        put?: never;
        post: operations["create_3"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/procurement/inbound/{id}": {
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
    "/store/procurement/inbound/{id}/items": {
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
    "/store/procurement/inventory-count": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["create_2"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/procurement/inventory-count/page": {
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
    "/store/procurement/inventory-count/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_11"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/procurement/inventory-count/{id}/download": {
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
    "/store/procurement/inventory-count/{id}/export": {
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
    "/store/procurement/inventory-count/{id}/items/page": {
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
    "/store/procurement/order": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_2"];
        put?: never;
        post: operations["create_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/procurement/order/audit/{id}": {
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
    "/store/procurement/order/close/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["close"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/procurement/order/status-count": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["statusCount"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/procurement/order/submit/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["submit_1"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/procurement/order/{id}": {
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
    "/store/procurement/reason": {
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
    "/store/promotion/coupon": {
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
    "/store/promotion/coupon/received": {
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
    "/store/promotion/coupon/status": {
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
    "/store/promotion/coupon/{couponId}": {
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
    "/store/promotion/coupon/{ids}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["delAllByIds"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/promotion/fullDiscount": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getFullDiscountByPage"];
        put: operations["editFullDiscount"];
        post: operations["addFullDiscount"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/promotion/fullDiscount/status/{id}": {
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
    "/store/promotion/fullDiscount/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_10"];
        put?: never;
        post?: never;
        delete: operations["deleteFullDiscount"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/promotion/group-buy": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getGroupBuyByPage"];
        put: operations["editGroupBuy"];
        post: operations["addGroupBuy"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/promotion/group-buy/goods/{groupBuyId}": {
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
    "/store/promotion/group-buy/status/{groupBuyId}": {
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
    "/store/promotion/group-buy/{groupBuyId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["deleteGroupBuy"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/promotion/group-buy/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_9"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/promotion/seckill": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSeckillPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/promotion/seckill/apply": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSeckillApplyPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/promotion/seckill/apply/{seckillApplyId}": {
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
    "/store/promotion/seckill/apply/{seckillId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["addSeckillApply"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/promotion/seckill/apply/{seckillId}/{id}": {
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
    "/store/promotion/seckill/{seckillId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSeckill"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/role": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_1"];
        put?: never;
        post: operations["add_2"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/role/{ids}": {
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
    "/store/role/{roleId}": {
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
    "/store/roleMenu/{roleId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_6"];
        put?: never;
        post: operations["save"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/setting/freightTemplate": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["list_2"];
        put?: never;
        post: operations["add_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/setting/freightTemplate/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["list"];
        put: operations["edit_2"];
        post?: never;
        delete: operations["edit_3"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/settings/log/getAllByPage": {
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
    "/store/settings/pageData/release/{id}": {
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
    "/store/settings/pageData/removePageData/{id}": {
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
    "/store/settings/pageData/save": {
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
    "/store/settings/pageData/update/{id}": {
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
    "/store/settings/pageData/{id}": {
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
    "/store/settings/pageData/{pageClientType}/pageDataList": {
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
    "/store/settings/storeSettings": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get"];
        put: operations["edit"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/settings/storeSettings/merchantEuid": {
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
    "/store/settings/storeSettings/mp-qrcode": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["mpQrcode"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/settings/storeSettings/storeAfterSaleAddress": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getStoreAfterSaleAddress"];
        put: operations["editStoreAfterSaleAddress"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/settings/storeSettings/storeDeliverGoodsAddress": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getStoreDeliverGoodsAddress"];
        put: operations["editStoreDeliverGoodsAddress"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/settings/storeSettings/storeDetail": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getStoreDetail"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/statistics/goods": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_5"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/statistics/index": {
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
    "/store/statistics/index/top100": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_4"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/statistics/order": {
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
    "/store/statistics/order/order": {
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
    "/store/statistics/order/overview": {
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
    "/store/statistics/order/refund": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["refund"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/statistics/refundOrder/getByPage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_3"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/statistics/refundOrder/getPrice": {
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
    "/store/statistics/report/goods-comparison": {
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
    "/store/statistics/report/goods-comparison/export": {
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
    "/store/statistics/report/goods-sales-summary": {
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
    "/store/statistics/report/goods-sales-summary/export": {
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
    "/store/statistics/report/sales-order-detail": {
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
    "/store/statistics/report/sales-order-detail/export": {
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
    "/store/statistics/report/store-performance": {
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
    "/store/statistics/report/store-performance/export": {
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
    "/store/statistics/view/list": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_2"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/stock/flow": {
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
    "/store/stock/outbound": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page"];
        put?: never;
        post: operations["create"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/stock/outbound/audit/{id}": {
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
    "/store/stock/outbound/cancel/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["cancel"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/stock/outbound/submit/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["submit"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/stock/outbound/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["detail"];
        put: operations["update"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/trade/receipt": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/trade/receipt/get/orderSn/{orderSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByOrderSn"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/trade/receipt/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_8"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/trade/receipt/{id}/invoicing": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["invoicing"];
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
        AppointmentGoodsExtSaveDTO: {
            /** Format: int32 */
            advanceBookingHours?: number;
            advanceBookingMode?: string;
            autoEndTime?: string;
            autoStartTime?: string;
            bookableDateMode?: string;
            /** Format: int32 */
            bookingDateRangeDays?: number;
            /** Format: int32 */
            cancelHours?: number;
            cancelMode?: string;
            /** Format: date-time */
            customDateEnd?: string;
            /** Format: date-time */
            customDateStart?: string;
            customWeekdays?: string;
            formSubmitMode?: string;
            goodsId: string;
            /** Format: int32 */
            serviceDurationMinutes?: number;
            serviceModes?: string;
            showRemainingQty?: boolean;
            slotDivisionMode?: string;
            slotTemplates?: components["schemas"]["AppointmentSlotTemplateDTO"][];
            systemFormId?: string;
            systemFormSnapshot?: string;
        };
        AppointmentGoodsExtVO: {
            /** Format: int32 */
            advanceBookingHours?: number;
            advanceBookingMode?: string;
            autoEndTime?: string;
            autoStartTime?: string;
            bookableDateMode?: string;
            /** Format: int32 */
            bookingDateRangeDays?: number;
            /** Format: int32 */
            cancelHours?: number;
            cancelMode?: string;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            /** Format: date-time */
            customDateEnd?: string;
            /** Format: date-time */
            customDateStart?: string;
            customWeekdays?: string;
            deleteFlag?: boolean;
            formSubmitMode?: string;
            goodsId?: string;
            id?: string;
            serviceAreaRequired?: boolean;
            /** Format: int32 */
            serviceDurationMinutes?: number;
            serviceModes?: string;
            showRemainingQty?: boolean;
            slotDivisionMode?: string;
            slotTemplates?: components["schemas"]["AppointmentSlotTemplate"][];
            storeId?: string;
            systemFormId?: string;
            systemFormSnapshot?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        AppointmentReassignDTO: {
            staffId: string;
        };
        AppointmentServiceStaffDTO: {
            clerkUserId: string;
            contactPhone?: string;
            id?: string;
            idPhotoUrl?: string;
            /** Format: int32 */
            sortOrder?: number;
            staffName: string;
            status?: string;
        };
        AppointmentServiceStaffVO: {
            clerkUserId?: string;
            contactPhone?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            idPhotoUrl?: string;
            /** Format: int32 */
            sortOrder?: number;
            staffName?: string;
            status?: string;
            storeId?: string;
        };
        AppointmentSlotTemplate: {
            /** Format: int32 */
            capacity?: number;
            enabled?: boolean;
            goodsId?: string;
            id?: string;
            skuId?: string;
            slotEndTime?: string;
            slotStartTime?: string;
            /** Format: int32 */
            sortOrder?: number;
            storeId?: string;
        };
        AppointmentSlotTemplateDTO: {
            /** Format: int32 */
            capacity?: number;
            enabled?: boolean;
            skuId?: string;
            slotEndTime?: string;
            slotStartTime?: string;
            /** Format: int32 */
            sortOrder?: number;
        };
        AppointmentStoreConfigDTO: {
            acceptOrderEnabled?: boolean;
            configJson?: string;
            serviceMode: string;
            workOrderVisible?: boolean;
        };
        AppointmentStoreConfigVO: {
            acceptOrderEnabled?: boolean;
            configJson?: string;
            id?: string;
            serviceMode?: string;
            storeId?: string;
            workOrderVisible?: boolean;
        };
        AppointmentSystemFormDTO: {
            formName: string;
            formSchema: string;
            id?: string;
            status?: string;
        };
        AppointmentSystemFormVO: {
            /** Format: date-time */
            createTime?: string;
            formName?: string;
            formSchema?: string;
            id?: string;
            status?: string;
            storeId?: string;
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
        AppointmentVerificationOrderVO: {
            codes?: components["schemas"]["AppointmentVerificationCodeVO"][];
            contactName?: string;
            contactPhone?: string;
            formAnswerJson?: string;
            orderSn?: string;
            orderStatus?: string;
            serviceMode?: string;
            /** Format: date-time */
            slotDate?: string;
            slotEndTime?: string;
            slotStartTime?: string;
            /** Format: int32 */
            totalCount?: number;
            /** Format: int32 */
            verifiedCount?: number;
            workOrderId?: string;
            workOrderSn?: string;
            workOrderStatus?: string;
            workOrderVisible?: boolean;
        };
        AppointmentVerificationResultVO: {
            allVerified?: boolean;
            code?: string;
            orderCompleted?: boolean;
            orderSn?: string;
            /** Format: int32 */
            seqNo?: number;
            serviceMode?: string;
            /** Format: int32 */
            totalCount?: number;
            /** Format: int32 */
            verifiedCount?: number;
            workOrderId?: string;
            workOrderSn?: string;
            workOrderStatus?: string;
            workOrderVisible?: boolean;
        };
        AppointmentVerifyCodeDTO: {
            code: string;
            staffId: string;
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
        AuditActionDTO: {
            pass?: boolean;
            remark?: string;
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
        CardKeyAddDTO: {
            cardNo: string;
            cardSecret: string;
            skuId: string;
        };
        CardKeyImportResultVO: {
            /** Format: int32 */
            failCount?: number;
            failRows?: components["schemas"]["FailRow"][];
            /** Format: int32 */
            successCount?: number;
        };
        CardKeyPoolVO: {
            /** Format: date-time */
            allocatedTime?: string;
            cardNo?: string;
            cardSecret?: string;
            /** Format: date-time */
            createTime?: string;
            goodsId?: string;
            id?: string;
            orderItemSn?: string;
            orderSn?: string;
            skuId?: string;
            status?: string;
        };
        CardKeySearchParams: {
            cardNo?: string;
            createTimeEnd?: string;
            createTimeStart?: string;
            goodsId?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            skuId?: string;
            sort?: string;
            status?: string;
            storeId?: string;
        };
        CardKeyStatsVO: {
            /** Format: int32 */
            allocatedCount?: number;
            /** Format: int32 */
            reservedCount?: number;
            skuId?: string;
            /** Format: int32 */
            unusedCount?: number;
            /** Format: int32 */
            voidedCount?: number;
        };
        CardKeyVO: {
            /** Format: date-time */
            allocatedTime?: string;
            cardNo?: string;
            cardSecret?: string;
            status?: string;
        };
        CategoryBrandVO: {
            id: string;
            name: string;
        };
        CategoryParameter: {
            categoryId?: string;
            parameterId?: string;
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
        ClerkAddDTO: {
            departmentId?: string;
            isSuper?: boolean;
            memberId: string;
            mobile: string;
            password: string;
            roles?: string[];
            username: string;
        };
        ClerkEditDTO: {
            departmentId?: string;
            isSuper?: boolean;
            password?: string;
            roles?: string[];
            status?: boolean;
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
        DamageReportCreateDTO: {
            /** Format: date-time */
            damageDate?: string;
            damageReasonId?: string;
            evidence?: string;
            items?: components["schemas"]["DamageReportItemDTO"][];
            remark?: string;
        };
        DamageReportItemDTO: {
            goodsId?: string;
            goodsName?: string;
            /** Format: int32 */
            quantity?: number;
            skuId?: string;
            /** Format: double */
            unitPrice?: number;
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
        DepartmentRoleVO: {
            departmentId?: string;
            id?: string;
            roleId?: string;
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
        DistributionGoodsBatchCheckDTO: {
            items: components["schemas"]["DistributionGoodsCheckItemDTO"][];
        };
        DistributionGoodsCheckItemDTO: {
            /** Format: double */
            commission: number;
            skuId: string;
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
        FailGoods: {
            /** Format: int32 */
            goodsNo?: number;
            reason?: string;
            rows?: string;
        };
        FailRow: {
            cardNo?: string;
            reason?: string;
            /** Format: int32 */
            row?: number;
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
        FinanceStoreFlowSearchParams: {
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
            sort?: string;
            startDate?: string;
            /** Format: date-time */
            startTime?: string;
            storeId?: string;
        };
        FootPrintQueryParams: {
            memberId?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            sort?: string;
            storeId?: string;
        };
        FreightTemplateChild: {
            area?: string;
            areaId?: string;
            /** Format: double */
            continuedCompany?: number;
            /** Format: double */
            continuedPrice?: number;
            /** Format: double */
            firstCompany?: number;
            /** Format: double */
            firstPrice?: number;
            freightTemplateId?: string;
            id?: string;
        };
        FreightTemplateVO: {
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            freightTemplateChildList?: components["schemas"]["FreightTemplateChild"][];
            id?: string;
            name?: string;
            pricingMethod?: string;
            storeId?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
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
        GoodsImportResultVO: {
            /** Format: int32 */
            failCount?: number;
            failList?: components["schemas"]["FailGoods"][];
            /** Format: int32 */
            successCount?: number;
        };
        GoodsIndexVO: {
            authFlag?: string;
            brandId?: string;
            brandName?: string;
            brandUrl?: string;
            /** Format: int32 */
            buyCount?: number;
            categoryNamePath?: string;
            categoryPath?: string;
            /** Format: int32 */
            commentNum?: number;
            goodsId?: string;
            goodsName?: string;
            goodsType?: string;
            goodsVideo?: string;
            /** Format: double */
            grade?: number;
            /** Format: int32 */
            highPraiseNum?: number;
            id?: string;
            intro?: string;
            marketEnable?: string;
            /** Format: double */
            marketPrice?: number;
            mobileIntro?: string;
            /** Format: int32 */
            point?: number;
            /** Format: double */
            price?: number;
            /** Format: double */
            promotionPrice?: number;
            recommend?: boolean;
            /** Format: date-time */
            releaseTime?: string;
            salesModel?: string;
            selfOperated?: boolean;
            sellingPoint?: string;
            small?: string;
            sn?: string;
            storeCategoryNamePath?: string;
            storeCategoryPath?: string;
            storeId?: string;
            storeName?: string;
            thumbnail?: string;
        };
        GoodsMarketScheduleDTO: {
            goodsIds: string[];
            reason?: string;
            status: string;
            /** Format: date-time */
            triggerTime: string;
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
        GoodsOperationDTO: {
            annualFeeExclusive?: boolean;
            appointmentSettings?: {
                [key: string]: unknown;
            };
            appointmentSlotTemplate?: {
                [key: string]: unknown;
            };
            brandId?: string;
            browsePermissions?: string;
            categoryPath?: string;
            goodsGalleryList?: string[];
            goodsName: string;
            goodsParamsDTOList?: components["schemas"]["GoodsParamsItemDTO"][];
            goodsTemplateFlag?: boolean;
            goodsType?: string;
            goodsUnit: string;
            goodsVideo?: string;
            info?: string;
            intro?: string;
            mobileIntro?: string;
            needingAttention?: string;
            /** Format: double */
            price: number;
            /** Format: int32 */
            quantity?: number;
            recommend?: boolean;
            regeneratorSkuFlag?: boolean;
            release?: boolean;
            /** @enum {string} */
            salesModel?: "RETAIL";
            sellingPoint?: string;
            skuList?: {
                [key: string]: unknown;
            }[];
            spuSn?: string;
            storeCategoryPath: string;
            templateId: string;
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
        GoodsSkuStockDTO: {
            /** Format: int32 */
            alertQuantity?: number;
            goodsId?: string;
            goodsName?: string;
            /** Format: int32 */
            quantity?: number;
            simpleSpecs?: string;
            skuId?: string;
            sn?: string;
            type?: string;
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
        IPageAppointmentServiceStaffVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["AppointmentServiceStaffVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageAppointmentSystemFormVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["AppointmentSystemFormVO"][];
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
        IPageCardKeyPoolVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["CardKeyPoolVO"][];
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
        IPageGoodsIndexVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["GoodsIndexVO"][];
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
        IPageOrderVerificationRecordVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["OrderVerificationRecordVO"][];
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
        IPageStockFlowVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["StockFlowVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageStockOutboundVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["StockOutboundVO"][];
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
        IPageStoreAddressVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["StoreAddressVO"][];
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
        IPageStoreRoleVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["StoreRoleVO"][];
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
        Item: {
            goodsId?: string;
            goodsName?: string;
            /** Format: int32 */
            quantity?: number;
            /** Format: double */
            retailPrice?: number;
            skuId?: string;
            /** Format: int32 */
            taxRate?: number;
            /** Format: double */
            unitPriceWithTax?: number;
        };
        MemberAddressDTO: {
            consigneeAddressIdPath: string;
            consigneeAddressPath: string;
            consigneeDetail: string;
            consigneeMobile?: string;
            consigneeName: string;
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
        OrderFulfillItemDTO: {
            /** Format: int32 */
            deliveryNum?: number;
            orderItemId?: string;
        };
        OrderFulfillParamsDTO: {
            deliveryRemark?: string;
            fulfillmentMode?: string;
            items?: components["schemas"]["OrderFulfillItemDTO"][];
            logisticsId?: string;
            logisticsNo?: string;
            orderSn?: string;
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
        OrderVerificationConfirmDTO: {
            code: string;
        };
        OrderVerificationGoodsVO: {
            goodsName?: string;
            image?: string;
            /** Format: int32 */
            num?: number;
            orderItemSn?: string;
            specs?: string;
        };
        OrderVerificationPreviewVO: {
            code?: string;
            goods?: components["schemas"]["OrderVerificationGoodsVO"][];
            orderSn?: string;
        };
        OrderVerificationRecordSearchParams: {
            /** Format: date-time */
            endTime?: string;
            goodsName?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            sort?: string;
            /** Format: date-time */
            startTime?: string;
            verifierName?: string;
        };
        OrderVerificationRecordVO: {
            code?: string;
            goodsName?: string;
            image?: string;
            orderItemSn?: string;
            orderSn?: string;
            specs?: string;
            /** Format: date-time */
            verifiedTime?: string;
            verifierName?: string;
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
        PlatformViewVO: {
            /** Format: date-time */
            date?: string;
            /** Format: int64 */
            pvNum?: number;
            storeId?: string;
            /** Format: int64 */
            uvNum?: number;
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
        ProcurementInboundCreateDTO: {
            certificateImages?: string;
            items?: components["schemas"]["Item"][];
            procurementOrderId?: string;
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
        ProcurementOrderCreateDTO: {
            items?: components["schemas"]["Item"][];
            remark?: string;
            stockReasonId?: string;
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
        ReceiptInvoicingDTO: {
            invoiceAddress: string;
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
        RefundOrderStatisticsDataVO: {
            /** Format: double */
            finalPrice?: number;
            memberName?: string;
            name?: string;
            refundSn?: string;
            specs?: string;
            storeName?: string;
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
        ResultMessageAfterSaleNumVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AfterSaleNumVO"];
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
        ResultMessageAppointmentGoodsExtVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AppointmentGoodsExtVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageAppointmentServiceStaffVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AppointmentServiceStaffVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageAppointmentSystemFormVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AppointmentSystemFormVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageAppointmentVerificationOrderVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AppointmentVerificationOrderVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageAppointmentVerificationResultVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AppointmentVerificationResultVO"];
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
        ResultMessageCardKeyImportResultVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["CardKeyImportResultVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageCardKeyPoolVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["CardKeyPoolVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageCardKeyStatsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["CardKeyStatsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageClerkVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["ClerkVO"];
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
        ResultMessageDamageReportVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DamageReportVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionGoodsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionGoodsVO"];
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
        ResultMessageFreightTemplateVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["FreightTemplateVO"];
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
        ResultMessageGoodsImportResultVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GoodsImportResultVO"];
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
        ResultMessageGoodsOperationDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GoodsOperationDTO"];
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
        ResultMessageIPageAfterSaleVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageAfterSaleVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageAppointmentServiceStaffVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageAppointmentServiceStaffVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageAppointmentSystemFormVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageAppointmentSystemFormVO"];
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
        ResultMessageIPageBillListVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageBillListVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageCardKeyPoolVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageCardKeyPoolVO"];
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
        ResultMessageIPageCouponVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageCouponVO"];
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
        ResultMessageIPageDistributionGoodsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDistributionGoodsVO"];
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
        ResultMessageIPageGoodsComparisonReportVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGoodsComparisonReportVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageGoodsIndexVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGoodsIndexVO"];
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
        ResultMessageIPageOrderComplaintVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageOrderComplaintVO"];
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
        ResultMessageIPageOrderVerificationRecordVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageOrderVerificationRecordVO"];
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
        ResultMessageIPageRefundOrderStatisticsDataVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageRefundOrderStatisticsDataVO"];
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
        ResultMessageIPageStockFlowVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageStockFlowVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageStockOutboundVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageStockOutboundVO"];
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
        ResultMessageIPageStoreAddressVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageStoreAddressVO"];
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
        ResultMessageIPageStoreRoleVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageStoreRoleVO"];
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
        ResultMessageListAppointmentServiceStaffVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AppointmentServiceStaffVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListAppointmentStoreConfigVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AppointmentStoreConfigVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListAppointmentSystemFormVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AppointmentSystemFormVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListCategoryBrandVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["CategoryBrandVO"][];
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
        ResultMessageListDepartmentRoleVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DepartmentRoleVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListDistributionGoodsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionGoodsVO"][];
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
        ResultMessageListFreightTemplateVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["FreightTemplateVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListGoodsParamsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GoodsParamsVO"][];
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
        ResultMessageListOrderLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["OrderLogVO"][];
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
        ResultMessageListPlatformViewVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["PlatformViewVO"][];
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
        ResultMessageListStoreDepartmentVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreDepartmentVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListStoreGoodsLabelVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreGoodsLabelVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListStoreLogisticsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreLogisticsVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListStoreMenuRoleVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreMenuRoleVO"][];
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
        ResultMessageMapStringLong: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: {
                [key: string]: number;
            };
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMapStringObject: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: {
                [key: string]: unknown;
            };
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
        ResultMessageMemberVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberVO"];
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
        ResultMessageOrderReceiptDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["OrderReceiptDTO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageOrderVerificationPreviewVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["OrderVerificationPreviewVO"];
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
        ResultMessageSeckillApplyVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["SeckillApplyVO"];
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
        ResultMessageStockOutboundVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StockOutboundVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageStoreAddressVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreAddressVO"];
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
        ResultMessageStoreDeliverGoodsAddressDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreDeliverGoodsAddressDTO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageStoreDepartmentVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreDepartmentVO"];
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
        ResultMessageStoreGoodsLabelVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreGoodsLabelVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageStoreIndexStatisticsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreIndexStatisticsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageStoreLogisticsDetailVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreLogisticsDetailVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageStorePeriodSummaryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StorePeriodSummaryVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageStoreRoleVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreRoleVO"];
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
        ResultMessageTraces: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["Traces"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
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
        SpecValueVO: {
            specImage?: string[];
            specName?: string;
            /** Format: int32 */
            specType?: number;
            specValue?: string;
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
        StockFlowSearchParams: {
            bizSn?: string;
            direction?: string;
            endDate?: string;
            flowType?: string;
            goodsName?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            skuId?: string;
            sort?: string;
            startDate?: string;
        };
        StockFlowVO: {
            /** Format: int32 */
            afterStock?: number;
            /** Format: int32 */
            beforeStock?: number;
            bizSn?: string;
            /** Format: date-time */
            createTime?: string;
            direction?: string;
            flowType?: string;
            goodsId?: string;
            goodsName?: string;
            id?: string;
            operator?: string;
            /** Format: int32 */
            quantity?: number;
            remark?: string;
            skuId?: string;
            specs?: string;
            storeId?: string;
            thumbnail?: string;
        };
        StockOutboundAuditDTO: {
            auditRemark?: string;
            pass: boolean;
        };
        StockOutboundCreateDTO: {
            items: components["schemas"]["StockOutboundItemDTO"][];
            reasonId: string;
            reasonName?: string;
            remark?: string;
        };
        StockOutboundItem: {
            goodsId?: string;
            goodsName?: string;
            goodsUnit?: string;
            itemRemark?: string;
            outboundId?: string;
            /** Format: int32 */
            quantity?: number;
            skuId?: string;
            specs?: string;
        };
        StockOutboundItemDTO: {
            goodsId?: string;
            goodsName?: string;
            goodsUnit?: string;
            itemRemark?: string;
            /** Format: int32 */
            quantity: number;
            skuId: string;
            specs?: string;
        };
        StockOutboundSearchParams: {
            endDate?: string;
            notConvert?: boolean;
            order?: string;
            outboundSn?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            sort?: string;
            startDate?: string;
            status?: string;
        };
        StockOutboundVO: {
            auditBy?: string;
            auditRemark?: string;
            /** Format: date-time */
            auditTime?: string;
            /** Format: date-time */
            completeTime?: string;
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            id?: string;
            items?: components["schemas"]["StockOutboundItem"][];
            outboundSn?: string;
            reasonId?: string;
            reasonName?: string;
            remark?: string;
            status?: string;
            storeId?: string;
            storeName?: string;
            /** Format: int32 */
            totalQuantity?: number;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
        };
        StockReasonVO: {
            category?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            reason?: string;
        };
        StoreAddressSaveDTO: {
            address: string;
            addressName: string;
            center?: string;
            mobile: string;
        };
        StoreAddressVO: {
            address?: string;
            addressName?: string;
            center?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            mobile?: string;
            storeId?: string;
        };
        StoreAfterSaleAddressDTO: {
            salesConsigneeAddressId?: string;
            salesConsigneeAddressPath?: string;
            salesConsigneeDetail?: string;
            salesConsigneeMobile?: string;
            salesConsigneeName?: string;
        };
        StoreAppealVO: {
            appealContent?: string;
            appealImages?: string;
            orderComplaintId?: string;
        };
        StoreDeliverGoodsAddressDTO: {
            salesConsignorAddressId?: string;
            salesConsignorAddressPath?: string;
            salesConsignorDetail?: string;
            salesConsignorMobile?: string;
            salesConsignorName?: string;
        };
        StoreDepartment: {
            id?: string;
            parentId: string;
            /** Format: double */
            sortOrder?: number;
            title: string;
        };
        StoreDepartmentRole: {
            departmentId?: string;
            id?: string;
            roleId?: string;
        };
        StoreDepartmentVO: {
            children?: components["schemas"]["StoreDepartmentVO"][];
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            deleteFlag?: boolean;
            id?: string;
            parentId?: string;
            /** Format: double */
            sortOrder?: number;
            storeId?: string;
            title?: string;
            updateBy?: string;
            /** Format: date-time */
            updateTime?: string;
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
        StoreGoodsLabel: {
            id?: string;
            labelName: string;
            /** Format: int32 */
            level?: number;
            parentId: string;
            sortOrder: number;
            storeId?: string;
        };
        StoreGoodsLabelVO: {
            children?: components["schemas"]["StoreGoodsLabelVO"][];
            id?: string;
            labelName?: string;
            /** Format: int32 */
            level?: number;
            parentId?: string;
            sortOrder?: number;
            storeId?: string;
        };
        StoreIndexStatisticsVO: {
            /** Format: int64 */
            alertQuantityNum?: number;
            /** Format: int64 */
            complaint?: number;
            /** Format: int64 */
            deliveredOrder?: number;
            /** Format: int64 */
            goodsNum?: number;
            /** Format: int64 */
            memberEvaluation?: number;
            /** Format: int32 */
            orderNum?: number;
            /** Format: double */
            orderPrice?: number;
            /** Format: int64 */
            returnGoods?: number;
            /** Format: int64 */
            returnMoney?: number;
            /** Format: int64 */
            seckillNum?: number;
            /** Format: int64 */
            selfPickNum?: number;
            /** Format: int32 */
            storeUV?: number;
            /** Format: int64 */
            unDeliveredOrder?: number;
            /** Format: int64 */
            unPaidOrder?: number;
            /** Format: int64 */
            waitAuth?: number;
            /** Format: int64 */
            waitCheckOrder?: number;
            /** Format: int64 */
            waitPayBill?: number;
            /** Format: int64 */
            waitUpper?: number;
        };
        StoreLogisticsCustomerDTO: {
            customerName?: string;
            customerPwd?: string;
            expType?: string;
            faceSheetFlag?: boolean;
            monthCode?: string;
            partnerName?: string;
            payType?: string;
            sendSite?: string;
            sendStaff?: string;
        };
        StoreLogisticsDetailVO: {
            /** Format: date-time */
            createTime?: string;
            customerName?: string;
            expType?: string;
            faceSheetFlag?: boolean;
            id?: string;
            logisticsId?: string;
            monthCode?: string;
            partnerName?: string;
            payType?: string;
            sendSite?: string;
            sendStaff?: string;
            storeId?: string;
        };
        StoreLogisticsVO: {
            faceSheetFlag?: boolean;
            id?: string;
            logisticsId?: string;
            name?: string;
            selected?: string;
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
        StoreMenuRole: {
            id?: string;
            isSuper?: boolean;
            menuId?: string;
            roleId?: string;
            storeId?: string;
        };
        StoreMenuRoleVO: {
            id?: string;
            isSuper?: boolean;
            menuId?: string;
            roleId?: string;
            storeId?: string;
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
        StorePeriodSummaryVO: {
            /** Format: double */
            billPrice?: number;
            /** Format: double */
            commissionPrice?: number;
            /** Format: double */
            distributionCommission?: number;
            /** Format: double */
            giftCardSubsidy?: number;
            /** Format: double */
            orderPrice?: number;
            /** Format: double */
            refundPrice?: number;
            /** Format: double */
            siteCouponCommission?: number;
            storeName?: string;
        };
        StoreRole: {
            defaultRole?: boolean;
            description?: string;
            id?: string;
            name: string;
        };
        StoreRoleVO: {
            /** Format: date-time */
            createTime?: string;
            defaultRole?: boolean;
            description?: string;
            id?: string;
            name?: string;
            storeId?: string;
        };
        StoreSettingDTO: {
            pageShow?: boolean;
            selfPickFlag?: boolean;
            storeAddressDetail?: string;
            storeAddressIdPath?: string;
            storeAddressPath?: string;
            storeCenter?: string;
            storeDesc?: string;
            storeLogo?: string;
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
        Studio: {
            anchorName?: string;
            anchorWechat?: string;
            coverImg?: string;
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
        Traces: {
            logisticCode?: string;
            shipper?: string;
            traces?: {
                [key: string]: unknown;
            }[];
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
    calendarMonth: {
        parameters: {
            query: {
                month: string;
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
                    "*/*": components["schemas"]["ResultMessageMapStringObject"];
                };
            };
        };
    };
    calendarDay: {
        parameters: {
            query: {
                date: string;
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
                    "*/*": components["schemas"]["ResultMessageMapStringObject"];
                };
            };
        };
    };
    listConfig: {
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
                    "*/*": components["schemas"]["ResultMessageListAppointmentStoreConfigVO"];
                };
            };
        };
    };
    saveConfig: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["AppointmentStoreConfigDTO"];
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
    saveGoodsExt: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["AppointmentGoodsExtSaveDTO"];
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
    getGoodsExt: {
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
                    "*/*": components["schemas"]["ResultMessageAppointmentGoodsExtVO"];
                };
            };
        };
    };
    pageStaff_1: {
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
                    "*/*": components["schemas"]["ResultMessageIPageAppointmentServiceStaffVO"];
                };
            };
        };
    };
    saveStaff_1: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["AppointmentServiceStaffDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageAppointmentServiceStaffVO"];
                };
            };
        };
    };
    listEnabledStaff: {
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
                    "*/*": components["schemas"]["ResultMessageListAppointmentServiceStaffVO"];
                };
            };
        };
    };
    deleteStaff_1: {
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
    getInStoreSettings: {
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
                    "*/*": components["schemas"]["ResultMessageMapStringObject"];
                };
            };
        };
    };
    saveInStoreSettings: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": {
                    [key: string]: unknown;
                };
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
    getOnSiteSettings: {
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
                    "*/*": components["schemas"]["ResultMessageMapStringObject"];
                };
            };
        };
    };
    saveOnSiteSettings: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": {
                    [key: string]: unknown;
                };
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
    pageStaff: {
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
                    "*/*": components["schemas"]["ResultMessageIPageAppointmentServiceStaffVO"];
                };
            };
        };
    };
    saveStaff: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["AppointmentServiceStaffDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageAppointmentServiceStaffVO"];
                };
            };
        };
    };
    deleteStaff: {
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
    pageSystemForms: {
        parameters: {
            query?: {
                formName?: string;
                pageNumber?: number;
                pageSize?: number;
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
                    "*/*": components["schemas"]["ResultMessageIPageAppointmentSystemFormVO"];
                };
            };
        };
    };
    saveSystemForm: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["AppointmentSystemFormDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageAppointmentSystemFormVO"];
                };
            };
        };
    };
    listEnabledSystemForms: {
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
                    "*/*": components["schemas"]["ResultMessageListAppointmentSystemFormVO"];
                };
            };
        };
    };
    getSystemForm: {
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
                    "*/*": components["schemas"]["ResultMessageAppointmentSystemFormVO"];
                };
            };
        };
    };
    deleteSystemForm: {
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
    getVerificationByOrderSn: {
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
                    "*/*": components["schemas"]["ResultMessageAppointmentVerificationOrderVO"];
                };
            };
        };
    };
    getOrderByVerificationCode_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                code: string;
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
                    "*/*": components["schemas"]["ResultMessageAppointmentVerificationOrderVO"];
                };
            };
        };
    };
    verifyCode: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["AppointmentVerifyCodeDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageAppointmentVerificationResultVO"];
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
    workOrderStatusCounts: {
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
                    "*/*": components["schemas"]["ResultMessageMapStringLong"];
                };
            };
        };
    };
    claimWorkOrder: {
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
    endService: {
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
    reassignWorkOrder: {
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
                "application/json": components["schemas"]["AppointmentReassignDTO"];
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
    page_6: {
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
    addCommodity: {
        parameters: {
            query: {
                commodityList: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["Commodity"][];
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
    delete_2: {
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
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    page_5: {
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
    add_6: {
        parameters: {
            query: {
                studio: components["schemas"]["Studio"];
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
    deleteInRoom: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                liveGoodsId: number;
                roomId: number;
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
    edit_8: {
        parameters: {
            query: {
                studio: components["schemas"]["Studio"];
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
    push: {
        parameters: {
            query: {
                goodsId: string;
            };
            header?: never;
            path: {
                liveGoodsId: number;
                roomId: number;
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
    page_4: {
        parameters: {
            query: {
                clerkQueryDTO: components["schemas"]["ClerkQueryDTO"];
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
                    "*/*": components["schemas"]["ResultMessageIPageClerkVO"];
                };
            };
        };
    };
    add_5: {
        parameters: {
            query: {
                clerkAddDTO: components["schemas"]["ClerkAddDTO"];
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
    deleteClerk: {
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
    disable: {
        parameters: {
            query: {
                status: boolean;
            };
            header?: never;
            path: {
                clerkId: string;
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
    get_5: {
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
                    "*/*": components["schemas"]["ResultMessageClerkVO"];
                };
            };
        };
    };
    edit_7: {
        parameters: {
            query: {
                clerkEditDTO: components["schemas"]["ClerkEditDTO"];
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
                    "*/*": components["schemas"]["ResultMessageClerkVO"];
                };
            };
        };
    };
    check: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                mobile: string;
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
    getUrl_1: {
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
                    "*/*": components["schemas"]["ResultMessageString"];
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
    delete_1: {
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
    getSmsCode: {
        parameters: {
            query?: never;
            header: {
                uuid: string;
            };
            path: {
                mobile: string;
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
                directoryPath: string;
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
    getByPage: {
        parameters: {
            query: {
                entity: components["schemas"]["StoreDepartment"];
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
                    "*/*": components["schemas"]["ResultMessageListStoreDepartmentVO"];
                };
            };
        };
    };
    save_2: {
        parameters: {
            query: {
                storeDepartment: components["schemas"]["StoreDepartment"];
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
                    "*/*": components["schemas"]["ResultMessageStoreDepartmentVO"];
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
    get_4: {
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
                    "*/*": components["schemas"]["ResultMessageStoreDepartmentVO"];
                };
            };
        };
    };
    update_4: {
        parameters: {
            query: {
                storeDepartment: components["schemas"]["StoreDepartment"];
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
                    "*/*": components["schemas"]["ResultMessageStoreDepartmentVO"];
                };
            };
        };
    };
    get_3: {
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
    update_3: {
        parameters: {
            query: {
                storeDepartmentRoles: string;
            };
            header?: never;
            path: {
                departmentId: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["StoreDepartmentRole"][];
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
    distributionGoods: {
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
    cancel_4: {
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
    distributionBatchCheckGoods: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DistributionGoodsBatchCheckDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListDistributionGoodsVO"];
                };
            };
        };
    };
    distributionCheckGoods: {
        parameters: {
            query: {
                commission: number;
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
                    "*/*": components["schemas"]["ResultMessageDistributionGoodsVO"];
                };
            };
        };
    };
    updateCommission: {
        parameters: {
            query: {
                commission: number;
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
                    "*/*": components["schemas"]["ResultMessageDistributionGoodsVO"];
                };
            };
        };
    };
    distributionOrder: {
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
    storeSummary: {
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
                    "*/*": components["schemas"]["ResultMessageStorePeriodSummaryVO"];
                };
            };
        };
    };
    exportStoreSummary: {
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
    exportStoreFlow: {
        parameters: {
            query: {
                params: components["schemas"]["FinanceStoreFlowSearchParams"];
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
    add_4: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["CardKeyAddDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageCardKeyPoolVO"];
                };
            };
        };
    };
    export_1: {
        parameters: {
            query: {
                params: components["schemas"]["CardKeySearchParams"];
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
    importCardKeys: {
        parameters: {
            query: {
                skuId: string;
            };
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
                    "*/*": components["schemas"]["ResultMessageCardKeyImportResultVO"];
                };
            };
        };
    };
    downloadImportTemplate: {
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
    list_3: {
        parameters: {
            query: {
                params: components["schemas"]["CardKeySearchParams"];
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
                    "*/*": components["schemas"]["ResultMessageIPageCardKeyPoolVO"];
                };
            };
        };
    };
    stats: {
        parameters: {
            query?: never;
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
                    "*/*": components["schemas"]["ResultMessageCardKeyStatsVO"];
                };
            };
        };
    };
    voidCard: {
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
    getListAll: {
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
                    "*/*": components["schemas"]["ResultMessageListCategoryVO"];
                };
            };
        };
    };
    queryBrands: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                categoryId: string;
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
                    "*/*": components["schemas"]["ResultMessageListCategoryBrandVO"];
                };
            };
        };
    };
    getCategoryParam: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                category_id: string;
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
                    "*/*": components["schemas"]["ResultMessageListGoodsParamsVO"];
                };
            };
        };
    };
    batchUpdateAlertQuantity: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["GoodsSkuStockDTO"][];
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
    save_1: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["GoodsOperationDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResultMessageString"];
                };
            };
        };
    };
    deleteGoods: {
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
    downloadStockTemplate: {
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
    freight: {
        parameters: {
            query: {
                goodsId: string[];
                templateId: string;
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
    importStockExcel: {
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
                    files: string;
                };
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
    getByPage_12: {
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
    getWarningStockByPage: {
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
    queryExportStock: {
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
                content?: never;
            };
        };
    };
    scheduleMarket: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["GoodsMarketScheduleDTO"];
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
    getSkuByList: {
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
                    "*/*": components["schemas"]["ResultMessageListGoodsSkuVO"];
                };
            };
        };
    };
    getSku: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                goodsId: string;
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
                    "*/*": components["schemas"]["ResultMessageMapStringObject"];
                };
            };
        };
    };
    underGoods: {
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
    updateAlertQuantity: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["GoodsSkuStockDTO"];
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
    updateStocks: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["GoodsSkuStockDTO"][];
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
    update_2: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                goodsId: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["GoodsOperationDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResultMessageGoodsOperationDTO"];
                };
            };
        };
    };
    getByPage_11: {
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
    download_1: {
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
    downloadV2: {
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
                    files: string;
                };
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
    importGoodsV2: {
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
                    files: string;
                };
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageGoodsImportResultVO"];
                };
            };
        };
    };
    list_1: {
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
                    "*/*": components["schemas"]["ResultMessageListStoreGoodsLabelVO"];
                };
            };
        };
    };
    edit_6: {
        parameters: {
            query: {
                storeGoodsLabel: components["schemas"]["StoreGoodsLabel"];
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
                    "*/*": components["schemas"]["ResultMessageStoreGoodsLabelVO"];
                };
            };
        };
    };
    add: {
        parameters: {
            query: {
                storeGoodsLabel: components["schemas"]["StoreGoodsLabel"];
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
                    "*/*": components["schemas"]["ResultMessageStoreGoodsLabelVO"];
                };
            };
        };
    };
    getStoreGoodsLabel: {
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
                    "*/*": components["schemas"]["ResultMessageStoreGoodsLabelVO"];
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
    getByPage_10: {
        parameters: {
            query: {
                evaluationQueryParams: components["schemas"]["EvaluationQueryParams"];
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
                    "*/*": components["schemas"]["ResultMessageMemberEvaluationVO"];
                };
            };
        };
    };
    reply: {
        parameters: {
            query: {
                reply: string;
                replyImage: string;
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
                    "*/*": components["schemas"]["ResultMessageMemberEvaluationVO"];
                };
            };
        };
    };
    getByPage_9: {
        parameters: {
            query: {
                params: components["schemas"]["FootPrintQueryParams"];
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
                    "*/*": components["schemas"]["ResultMessageIPageGoodsIndexVO"];
                };
            };
        };
    };
    get_7: {
        parameters: {
            query: {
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
                    "*/*": components["schemas"]["ResultMessageIPageStoreAddressVO"];
                };
            };
        };
    };
    add_3: {
        parameters: {
            query: {
                dto: components["schemas"]["StoreAddressSaveDTO"];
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
                    "*/*": components["schemas"]["ResultMessageStoreAddressVO"];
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
                    "*/*": components["schemas"]["ResultMessageStoreAddressVO"];
                };
            };
        };
    };
    edit_5: {
        parameters: {
            query: {
                dto: components["schemas"]["StoreAddressSaveDTO"];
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
                    "*/*": components["schemas"]["ResultMessageStoreAddressVO"];
                };
            };
        };
    };
    delByIds: {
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
    getStoreInfo: {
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
                    "*/*": components["schemas"]["ResultMessageStoreVO"];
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
                    "*/*": components["schemas"]["ResultMessageMemberVO"];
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
                    "*/*": components["schemas"]["ResultMessageListStoreMenuVO"];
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
    getPage: {
        parameters: {
            query: {
                pageVo: components["schemas"]["PageVO"];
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
                    "*/*": components["schemas"]["ResultMessageIPageStoreMessageVO"];
                };
            };
        };
    };
    getPage_1: {
        parameters: {
            query: {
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
                    "*/*": components["schemas"]["ResultMessageMapStringObject"];
                };
            };
        };
    };
    disabled: {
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
    readMessage: {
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
    reductionMessage: {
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
    confirm: {
        parameters: {
            query: {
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
    exportAfterSaleOrder: {
        parameters: {
            query: {
                afterSaleSearchParams?: string;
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
    getStoreAfterSaleAddress_1: {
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
    getByPage_8: {
        parameters: {
            query: {
                afterSaleSearchParams?: string;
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
    get_18: {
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
    examine: {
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
    downLoadDeliverExcel_1: {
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
                    "*/*": components["schemas"]["ResultMessageBillVO"];
                };
            };
        };
    };
    getByPage_7: {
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
    getDistributionFlow: {
        parameters: {
            query: {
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
    get_1: {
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
    update_1: {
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
    appeal: {
        parameters: {
            query: {
                storeAppealVO: components["schemas"]["StoreAppealVO"];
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
    updateStatus: {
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
    get_16: {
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
    batchDeliver: {
        parameters: {
            query: {
                files: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: {
            content: {
                "multipart/form-data": {
                    /** Format: binary */
                    files: string;
                };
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
    downLoadDeliverExcel: {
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
    getOrderByVerificationCode: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                verificationCode: string;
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
    getPackage: {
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
    getTracesList: {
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
    take: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                orderSn: string;
                verificationCode: string;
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
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    updateOrderPrice: {
        parameters: {
            query: {
                orderPrice: number;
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
    confirmVerification: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["OrderVerificationConfirmDTO"];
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
    previewVerification: {
        parameters: {
            query: {
                code: string;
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
                    "*/*": components["schemas"]["ResultMessageOrderVerificationPreviewVO"];
                };
            };
        };
    };
    verificationRecords: {
        parameters: {
            query: {
                params: components["schemas"]["OrderVerificationRecordSearchParams"];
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
                    "*/*": components["schemas"]["ResultMessageIPageOrderVerificationRecordVO"];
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
    cancel_2: {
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
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    createElectronicsFaceSheet: {
        parameters: {
            query: {
                logisticsId: string;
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
    fulfill: {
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
                "application/json": components["schemas"]["OrderFulfillParamsDTO"];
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
    shunFengDelivery: {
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
    get_15: {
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
                    "*/*": components["schemas"]["ResultMessageListOrderLogVO"];
                };
            };
        };
    };
    getByPage_6: {
        parameters: {
            query: {
                articleSearchParams: components["schemas"]["ArticleSearchParams"];
                pageVO?: string;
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
                    "*/*": components["schemas"]["ResultMessageArticleVO"];
                };
            };
        };
    };
    get_13: {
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
                    "*/*": components["schemas"]["ResultMessageListStoreLogisticsVO"];
                };
            };
        };
    };
    getChecked: {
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
                    "*/*": components["schemas"]["ResultMessageListStoreLogisticsVO"];
                };
            };
        };
    };
    getCheckedFaceSheet: {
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
                    "*/*": components["schemas"]["ResultMessageListStoreLogisticsVO"];
                };
            };
        };
    };
    getUrl: {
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
                    "*/*": components["schemas"]["ResultMessageString"];
                };
            };
        };
    };
    cancel_3: {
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
    checked: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                logisticsId: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["StoreLogisticsCustomerDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageStoreLogisticsDetailVO"];
                };
            };
        };
    };
    getStoreLogistics: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                logisticsId: string;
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
                    "*/*": components["schemas"]["ResultMessageStoreLogisticsDetailVO"];
                };
            };
        };
    };
    updateStoreLogistics: {
        parameters: {
            query: {
                storeLogisticsCustomerDTO: components["schemas"]["StoreLogisticsCustomerDTO"];
            };
            header?: never;
            path: {
                logisticsId: string;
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
                    "*/*": components["schemas"]["ResultMessageStoreLogisticsDetailVO"];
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
    modifyPass: {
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
                    "*/*": components["schemas"]["ResultMessageMemberVO"];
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
    resetByMobile_1: {
        parameters: {
            query: {
                code: string;
                mobile: string;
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
                    "*/*": components["schemas"]["ResultMessageMemberVO"];
                };
            };
        };
    };
    resetByMobile: {
        parameters: {
            query: {
                newPassword: string;
                password: string;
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
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    smsLogin: {
        parameters: {
            query: {
                code: string;
                mobile: string;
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
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    userLogin: {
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
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    create_4: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DamageReportCreateDTO"];
            };
        };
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
    page_10: {
        parameters: {
            query: {
                endDate?: string;
                page: components["schemas"]["PageVO"];
                startDate?: string;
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
                    "*/*": components["schemas"]["ResultMessageIPageDamageReportVO"];
                };
            };
        };
    };
    statusCount_1: {
        parameters: {
            query?: {
                endDate?: string;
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
                content: {
                    "*/*": components["schemas"]["ResultMessageMapStringLong"];
                };
            };
        };
    };
    get_12: {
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
    approve: {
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
    cancel_1: {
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
    complete: {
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
    reject: {
        parameters: {
            query: {
                remark: string;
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
                    "*/*": components["schemas"]["ResultMessageDamageReportVO"];
                };
            };
        };
    };
    submit_2: {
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
    page_3: {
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
    create_3: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["ProcurementInboundCreateDTO"];
            };
        };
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
    create_2: {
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
                    "*/*": components["schemas"]["ResultMessageInventoryCountVO"];
                };
            };
        };
    };
    page_9: {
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
    get_11: {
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
    export: {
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
    page_2: {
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
    create_1: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["ProcurementOrderCreateDTO"];
            };
        };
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
    audit_1: {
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
                "application/json": components["schemas"]["AuditActionDTO"];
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
    close: {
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
    statusCount: {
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
                    "*/*": components["schemas"]["ResultMessageMapStringLong"];
                };
            };
        };
    };
    submit_1: {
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
    page_8: {
        parameters: {
            query: {
                category: string;
                pageVO: components["schemas"]["PageVO"];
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
                    "*/*": components["schemas"]["ResultMessageIPageStockReasonVO"];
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
    getCouponList_1: {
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
    delAllByIds: {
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
    getFullDiscountByPage: {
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
    editFullDiscount: {
        parameters: {
            query: {
                fullDiscountVO: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["FullDiscountVO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResultMessageString"];
                };
            };
        };
    };
    addFullDiscount: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["FullDiscountVO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResultMessageFullDiscountVO"];
                };
            };
        };
    };
    updateCouponStatus: {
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
    get_10: {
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
    deleteFullDiscount: {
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
    editGroupBuy: {
        parameters: {
            query: {
                groupBuy: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["GroupBuyVO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResultMessageString"];
                };
            };
        };
    };
    addGroupBuy: {
        parameters: {
            query: {
                groupBuy: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["GroupBuyVO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResultMessageString"];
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
                    "*/*": components["schemas"]["ResultMessageString"];
                };
            };
        };
    };
    deleteGroupBuy: {
        parameters: {
            query?: never;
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
                    "*/*": components["schemas"]["ResultMessageString"];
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
                    "*/*": components["schemas"]["ResultMessageGroupBuyVO"];
                };
            };
        };
    };
    getSeckillPage: {
        parameters: {
            query: {
                pageVo: components["schemas"]["PageVO"];
                queryParam: components["schemas"]["SeckillSearchParams"];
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
    getSeckillApplyPage: {
        parameters: {
            query: {
                pageVo: components["schemas"]["PageVO"];
                queryParam: components["schemas"]["SeckillSearchParams"];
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
    getSeckillApply: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                seckillApplyId: string;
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
                    "*/*": components["schemas"]["ResultMessageSeckillApplyVO"];
                };
            };
        };
    };
    addSeckillApply: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                seckillId: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["SeckillApplyVO"][];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResultMessageString"];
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
    getSeckill: {
        parameters: {
            query?: never;
            header?: never;
            path: {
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
                    "*/*": components["schemas"]["ResultMessageSeckillVO"];
                };
            };
        };
    };
    page_1: {
        parameters: {
            query: {
                pageVo: components["schemas"]["PageVO"];
                storeRole: components["schemas"]["StoreRole"];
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
                    "*/*": components["schemas"]["ResultMessageIPageStoreRoleVO"];
                };
            };
        };
    };
    add_2: {
        parameters: {
            query: {
                storeRole: components["schemas"]["StoreRole"];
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
                    "*/*": components["schemas"]["ResultMessageStoreRoleVO"];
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
    edit_4: {
        parameters: {
            query: {
                storeRole: components["schemas"]["StoreRole"];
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
                    "*/*": components["schemas"]["ResultMessageStoreRoleVO"];
                };
            };
        };
    };
    get_6: {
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
                    "*/*": components["schemas"]["ResultMessageListStoreMenuRoleVO"];
                };
            };
        };
    };
    save: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                roleId: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["StoreMenuRole"][];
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
    list_2: {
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
                    "*/*": components["schemas"]["ResultMessageListFreightTemplateVO"];
                };
            };
        };
    };
    add_1: {
        parameters: {
            query: {
                freightTemplateVO: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["FreightTemplateVO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageFreightTemplateVO"];
                };
            };
        };
    };
    list: {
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
                    "*/*": components["schemas"]["ResultMessageFreightTemplateVO"];
                };
            };
        };
    };
    edit_2: {
        parameters: {
            query: {
                freightTemplateVO: string;
            };
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["FreightTemplateVO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageFreightTemplateVO"];
                };
            };
        };
    };
    edit_3: {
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
    getAllByPage: {
        parameters: {
            query: {
                key: string;
                operatorName: string;
                pageVo: components["schemas"]["PageVO"];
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
    pageDataList: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
            };
            header?: never;
            path: {
                pageClientType: string;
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
                    "*/*": components["schemas"]["ResultMessageIPagePageDataListVO"];
                };
            };
        };
    };
    get: {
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
                    "*/*": components["schemas"]["ResultMessageStoreVO"];
                };
            };
        };
    };
    edit: {
        parameters: {
            query: {
                storeSettingDTO: components["schemas"]["StoreSettingDTO"];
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
    edit_1: {
        parameters: {
            query: {
                merchantEuid: string;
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
    mpQrcode: {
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
                    "*/*": components["schemas"]["ResultMessageString"];
                };
            };
        };
    };
    getStoreAfterSaleAddress: {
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
                    "*/*": components["schemas"]["ResultMessageStoreAfterSaleAddressDTO"];
                };
            };
        };
    };
    editStoreAfterSaleAddress: {
        parameters: {
            query: {
                storeAfterSaleAddressDTO: components["schemas"]["StoreAfterSaleAddressDTO"];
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
    getStoreDeliverGoodsAddress: {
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
                    "*/*": components["schemas"]["ResultMessageStoreDeliverGoodsAddressDTO"];
                };
            };
        };
    };
    editStoreDeliverGoodsAddress: {
        parameters: {
            query: {
                storeDeliverGoodsAddressDTO: components["schemas"]["StoreDeliverGoodsAddressDTO"];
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
    getStoreDetail: {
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
                    "*/*": components["schemas"]["ResultMessageStoreDetailVO"];
                };
            };
        };
    };
    getByPage_5: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["GoodsStatisticsQueryParam"];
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
    index: {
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
                    "*/*": components["schemas"]["ResultMessageStoreIndexStatisticsVO"];
                };
            };
        };
    };
    getByPage_4: {
        parameters: {
            query: {
                statisticsQueryParam: components["schemas"]["GoodsStatisticsQueryParam"];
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
    overview: {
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
    refund: {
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
    getByPage_3: {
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
    getByPage_2: {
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
    page_7: {
        parameters: {
            query: {
                params: components["schemas"]["StockFlowSearchParams"];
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
                    "*/*": components["schemas"]["ResultMessageIPageStockFlowVO"];
                };
            };
        };
    };
    page: {
        parameters: {
            query: {
                params: components["schemas"]["StockOutboundSearchParams"];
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
                    "*/*": components["schemas"]["ResultMessageIPageStockOutboundVO"];
                };
            };
        };
    };
    create: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["StockOutboundCreateDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageStockOutboundVO"];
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
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["StockOutboundAuditDTO"];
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
    cancel: {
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
    submit: {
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
    detail: {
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
                    "*/*": components["schemas"]["ResultMessageStockOutboundVO"];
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
                "application/json": components["schemas"]["StockOutboundCreateDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageStockOutboundVO"];
                };
            };
        };
    };
    getByPage_1: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                receiptSearchParams: components["schemas"]["ReceiptSearchParams"];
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
    getByOrderSn: {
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
                    "*/*": components["schemas"]["ResultMessageOrderReceiptDTO"];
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
                    "*/*": components["schemas"]["ResultMessageOrderReceiptDTO"];
                };
            };
        };
    };
    invoicing: {
        parameters: {
            query: {
                receiptInvoicingDTO: components["schemas"]["ReceiptInvoicingDTO"];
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
                    "*/*": components["schemas"]["ResultMessageOrderReceiptDTO"];
                };
            };
        };
    };
}
