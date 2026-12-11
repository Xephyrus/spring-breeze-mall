/**
 * 本文件由 scripts/gen-api-contracts.mjs 从 docs/openapi/*.json 生成，不要手改。
 *
 * 重新生成：pnpm api:types
 * 校验最新：pnpm api:types:check（CI 会跑）
 */

export interface paths {
    "/buyer/appointment/checkout/bind": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["bindCheckout"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/appointment/goods/{goodsId}/ext": {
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
    "/buyer/appointment/order/{orderSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getBuyerOrderDetail"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/appointment/slots": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["listSlots"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/broadcast/studio": {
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
    "/buyer/broadcast/studio/getLiveInfo/{roomId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getLiveInfo"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/common/IM": {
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
    "/buyer/common/region/allCity": {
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
    "/buyer/common/region/item/{id}": {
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
    "/buyer/common/region/name": {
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
    "/buyer/common/region/region": {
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
    "/buyer/common/site": {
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
    "/buyer/common/site/category-page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["categoryPageSetting"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/common/site/theme": {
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
    "/buyer/common/slider/{verificationEnums}": {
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
    "/buyer/common/sms/{verificationEnums}/{mobile}": {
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
    "/buyer/common/upload/file": {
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
    "/buyer/distribution/bank-card": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["list"];
        put?: never;
        post: operations["add_3"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/bank-card/{id}": {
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
    "/buyer/distribution/bank-card/{id}/default": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["setDefault"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/cash": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["casHistory"];
        put?: never;
        post: operations["cash"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/cash/walletLog": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["walletLog"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getDistribution"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution/bindingDistribution/{distributionId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["bindingDistribution"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution/customers": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["customers"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution/customers/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["customerDetail"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution/customers/{id}/starred": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["updateCustomerStarred"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution/grades": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["gradeList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution/invite-card": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["inviteCard"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution/invite/invitees": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["invitees"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution/parent": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["parentInfo"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution/performance": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["performance"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution/promotion-poster": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["promotionPoster"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution/recruit/apply": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["recruitApply"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution/recruit/inviter": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["recruitInviter"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution/recruit/page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["recruitPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution/recruit/pending-token": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["savePendingRecruitToken"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution/recruit/progress": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["recruitProgress"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/distribution/share-visit": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["shareVisit"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/goods": {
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
    "/buyer/distribution/goods/featured": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["featuredGoods"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/goods/poster-context": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["posterContext"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/goods/setting": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["goodsSetting"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/goods/share-context": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["shareContext"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/order/orders": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["buyerOrders"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/distribution/order/orders/detail": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["buyerOrderDetail"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/goods/category/get/{parentId}": {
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
    "/buyer/goods/goods": {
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
    "/buyer/goods/goods/get/{goodsId}": {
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
    "/buyer/goods/goods/hot-words": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getGoodsHotWords"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/goods/goods/search": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["searchGoods"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/goods/goods/search/related": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["searchGoodsRelated"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/goods/goods/sku": {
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
    "/buyer/goods/goods/sku/{goodsId}/{skuId}": {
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
    "/buyer/live/message": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["sendMessage"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/live/room/list": {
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
    "/buyer/live/room/page": {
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
    "/buyer/live/room/polling/{id}": {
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
    "/buyer/live/room/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getById"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/live/user/view": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["viewUser"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/address": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page"];
        put: operations["editShippingAddress"];
        post: operations["addShippingAddress"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/address/delById/{id}": {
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
    "/buyer/member/address/get/default": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getDefaultShippingAddress"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/address/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getShippingAddress"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/benefit/current": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["current_2"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/collection/GOODS": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["goodsList_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/collection/add/GOODS/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["addGoodsCollection_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/collection/delete/GOODS/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["deleteGoodsCollection_1"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/collection/isCollection/GOODS/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["isCollection_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/evaluation": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["queryMineEvaluation"];
        put?: never;
        post: operations["save_3"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/evaluation/get/{id}": {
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
    "/buyer/member/evaluation/{goodsId}/evaluationNumber": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["queryEvaluationNumber"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/evaluation/{goodsId}/goodsEvaluation": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["queryGoodsEvaluation"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/footprint": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage_8"];
        put?: never;
        post?: never;
        delete: operations["deleteAll"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/footprint/delByIds/{ids}": {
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
    "/buyer/member/footprint/getFootprintNum": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getFootprintNum"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/footprint/history": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getMemberHistory"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/memberGrade/current": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["current_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/memberGrade/list": {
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
    "/buyer/member/memberGrade/rules": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["rules"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/memberPointsHistory/getByPage": {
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
    "/buyer/member/memberPointsHistory/getMemberPointsHistoryVO": {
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
    "/buyer/member/paid/current": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["current"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/paid/orders": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["orders"];
        put?: never;
        post: operations["buy"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/paid/orders/{sn}": {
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
    "/buyer/member/paid/orders/{sn}/cancel": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["cancel_3"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/paid/quotes": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["quotes"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/storeCollection/STORE": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["goodsList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/storeCollection/add/STORE/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["addGoodsCollection"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/storeCollection/delete/STORE/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        delete: operations["deleteGoodsCollection"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/storeCollection/isCollection/STORE/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["isCollection"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/member/withdrawApply": {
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
    "/buyer/member/withdrawApply/wechat/transfer/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getWechatTransferInfo"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/members/sign": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["memberSign"];
        put?: never;
        post: operations["memberSign_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/message/member": {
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
    "/buyer/message/member/{message_id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get"];
        put: operations["read"];
        post?: never;
        delete: operations["deleteMessage_1"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/message/wechatOfficialAccount": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_10"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/order/afterSale/applyAfterSaleInfo/{sn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["applyAfterSaleInfo"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/order/afterSale/cancel/{afterSaleSn}": {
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
    "/buyer/order/afterSale/delivery/{afterSaleSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["delivery"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/order/afterSale/get/afterSaleReason/{serviceType}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getAfterSaleReason"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/order/afterSale/get/getAfterSaleLog/{sn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getAfterSaleLog"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/order/afterSale/get/{sn}": {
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
    "/buyer/order/afterSale/getStoreAfterSaleAddress/{sn}": {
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
    "/buyer/order/afterSale/page": {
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
    "/buyer/order/afterSale/save/{orderItemSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["save_2"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/order/complain": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_1"];
        put?: never;
        post: operations["add_2"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/order/complain/communication": {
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
    "/buyer/order/complain/status/{id}": {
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
    "/buyer/order/complain/{id}": {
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
    "/buyer/order/order": {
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
    "/buyer/order/order/getMapTraces/{orderSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["getMapTraces"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/order/order/getPackage/{orderSn}": {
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
    "/buyer/order/order/getTraces/{orderSn}": {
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
    "/buyer/order/order/getTracesList/{orderSn}": {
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
    "/buyer/order/order/receipt/{orderSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["invoice"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/order/order/{orderSn}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["detail_2"];
        put?: never;
        post?: never;
        delete: operations["deleteOrder"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/order/order/{orderSn}/cancel": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["cancel_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/order/order/{orderSn}/receiving": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["receiving"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/other/appVersion/appVersion/{appType}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["appVersion"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/other/appVersion/{appType}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getAppVersion"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/other/article": {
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
    "/buyer/other/article/articleCategory/list": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getArticleCategoryList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/other/article/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_7"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/other/article/type/{type}": {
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
    "/buyer/other/feedback": {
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
    "/buyer/other/logistics": {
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
    "/buyer/other/pageData": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_6"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/other/pageData/get/{id}": {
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
    "/buyer/other/pageData/getIndex": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getIndex"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/other/pageData/getSpecial": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSpecial"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/other/pageData/getStore": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getShopPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/other/wechat/h5/callback": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["h5CallbackCheck"];
        put?: never;
        post: operations["h5Callback"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/other/wechat/h5/qrcode": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["h5QrCode"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/connect/bind": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["unionIDBind"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/connect/bind/list": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["bindList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/connect/bind/unbind": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["unionIDBind_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/connect/connect/app/login": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["unionLogin"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/connect/connect/login/web/{type}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["webAuthorize"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/connect/connect/result": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["callBackResult"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/connect/miniProgram/auto-login": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["autoLogin_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/connect/miniProgram/mp/qrcode": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["qrcode"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/connect/miniProgram/mp/unlimited": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["unlimited"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/connect/miniProgram/mp/unlimited/scene": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getScene"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/connect/miniProgram/subscribeMessage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["autoLogin"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/member": {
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
    "/buyer/passport/member/app_confirm": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["appSConfirm"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/member/app_scanner": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["appScanner"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/member/bindMobile": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["bindMobile"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/member/canInitPassword": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["canInitPassword"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/member/cancellation": {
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
    "/buyer/passport/member/editOwn": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["editOwn"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/member/getImUser": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getImUser"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/member/getImUserDetail/{memberId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getImUserDetail"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/member/initPassword": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["initPassword"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/member/logout": {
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
    "/buyer/passport/member/modifyPass": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["modifyPass"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/member/pc_session": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["createPcSession"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/member/refresh/{refreshToken}": {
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
    "/buyer/passport/member/register": {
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
    "/buyer/passport/member/resetByMobile": {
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
    "/buyer/passport/member/resetPassword": {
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
    "/buyer/passport/member/session_login/{token}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["loginWithSession"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/member/share/mall": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["shareMall"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/member/share/register/code": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getRegisterShareCode"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/passport/member/smsLogin": {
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
    "/buyer/passport/member/userLogin": {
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
    "/buyer/payment/cashier/callback/{paymentMethod}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["callback"];
        put?: never;
        post: operations["callback_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/payment/cashier/notify/{paymentMethod}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["notify_2"];
        put?: never;
        post: operations["notify_3"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/payment/cashier/pay/{paymentMethod}/{paymentClient}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["payment"];
        put?: never;
        post: operations["payWithBody"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/payment/cashier/result": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["paymentResult"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/payment/cashier/tradeDetail": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["paymentParams"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/payment/cashier/transfer/notify/{paymentMethod}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["transferNotifyUrl"];
        put?: never;
        post: operations["transferNotifyUrl_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/payment/cashierRefund/notify/{paymentMethod}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["notify"];
        put?: never;
        post: operations["notify_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/payment/success-page": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_3"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/bargain-goods": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["bargainActivityGoodsPage"];
        put?: never;
        post: operations["launchBargainActivity"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/bargain-goods/bargainActivity/mine/": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getPointsGoodsPage_2"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/bargain-goods/getBargainActivity": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["getBargainActivity"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/bargain-goods/getBargainActivity/logs": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getBargainActivityLog"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/bargain-goods/help/{bargainActivityId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["helpBargain"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/bargain-goods/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getBargainActivityGoods"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/coupon": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCouponList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/coupon/activity": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["activity"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/coupon/canUse": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCouponsByCanUse"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/coupon/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_5"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/coupon/getCoupons": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCoupons"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/coupon/getCouponsNum": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getMemberCouponsNum"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/coupon/package/receive/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["receiveCouponPackage"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/coupon/package/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getCouponPackageDetail"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/coupon/receive/live/{liveRoomId}/{couponId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["receiveLiveCoupon"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/coupon/receive/{couponId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["receiveCoupon"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/giftCardCash/memberCard": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["pageMemberCards"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/giftCardCash/memberCard/bind": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["bindMemberCard"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/giftCardCash/memberCard/{memberCardId}/activate": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["activateMemberCard"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/group-buy": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getGroupBuyCategory"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/group-buy/share": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["share"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/group-buy/{groupBuyId}/members": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getGroupBuyMember"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/lottery": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["activities"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/lottery/records": {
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
    "/buyer/promotion/lottery/{id}/chances": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["chances"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/lottery/{id}/draw": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["draw"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/pickupCard/preview": {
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
    "/buyer/promotion/pickupCard/redeem": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["redeem"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/pickupCard/{id}": {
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
    "/buyer/promotion/pointsGoods": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getPointsGoodsPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/pointsGoods/category": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_2"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/pointsGoods/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getPointsGoodsPage_1"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/seckill": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSeckillTime"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/promotion/seckill/{timeline}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSeckillGoods"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/store/address/page/{storeId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_4"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/store/address/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_3"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/store/store": {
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
    "/buyer/store/store/apply": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["apply"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/store/store/apply/first": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["applyFirstStep_2"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/store/store/apply/second": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["applyFirstStep_1"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/store/store/apply/third": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["applyFirstStep"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/store/store/get/detail/{id}": {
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
    "/buyer/store/store/get/licencePhoto/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["licencePhoto"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/store/store/label/get/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["storeGoodsLabel"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/store/store/store": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getStoreUser"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/store/store/store/{storeId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getStoreUserDetail"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["add_1"];
        delete: operations["clean"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts/all": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["cartAll"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts/checked": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["cartChecked"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts/count": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["cartCount"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts/coupon/num": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["cartCouponNum"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts/create/trade": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["crateTrade"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts/select/coupon": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["selectCoupon"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts/select/giftCard": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["selectGiftCard"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts/select/receipt": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["selectReceipt"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts/shippingAddress": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["shippingAddress"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts/shippingMethod": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["shippingMethod"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts/shippingMethodList": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["shippingMethodList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts/sku/checked": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["updateAll"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts/sku/checked/{skuId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["updateChecked"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts/sku/num/{skuId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["update_1"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts/sku/remove": {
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
    "/buyer/trade/carts/store/{storeId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["updateStoreAll"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/carts/storeAddress": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["shippingSelfPickAddress"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/receipt": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getPage"];
        put?: never;
        post: operations["save"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/receipt/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getDetail"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/trade/recharge": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["create"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/wallet/log": {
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
    "/buyer/wallet/receipt": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["page_1"];
        put?: never;
        post: operations["add"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/wallet/receipt/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["update"];
        post?: never;
        delete: operations["deleteMessage"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/wallet/recharge": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByPage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/wallet/wallet": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_2"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/wallet/wallet/check": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["checkPassword"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/wallet/wallet/set-password": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["setPassword"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/wallet/wallet/update-password/ordinary": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["updatePassword"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/wallet/wallet/withdrawal": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post: operations["withdrawal"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/buyer/wallet/wallet/withdrawalSettingVO": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["minPrice"];
        put?: never;
        post?: never;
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
        AfterSaleApplyVO: {
            /** @enum {string} */
            accountType?: "ALIPAY,WECHATPAY,MEMBERWALLET,BANKTRANSFER";
            /** Format: double */
            applyRefundPrice?: number;
            goodsId?: string;
            goodsName?: string;
            /** Format: double */
            goodsPrice?: number;
            image?: string;
            memberId?: string;
            /** Format: int32 */
            num?: number;
            orderItemSn?: string;
            /** @enum {string} */
            refundWay?: "ORIGINAL,OFFLINE";
            returnGoods?: boolean;
            returnMoney?: boolean;
            skuId?: string;
        };
        AfterSaleDTO: {
            /** @enum {string} */
            accountType?: "ALIPAY,WECHATPAY,BANKTRANSFER";
            /** Format: double */
            applyRefundPrice?: number;
            bankAccountName?: string;
            bankAccountNumber?: string;
            bankDepositName?: string;
            goodsId?: string;
            images?: string;
            /** Format: int32 */
            num: number;
            orderItemSn?: string;
            problemDesc?: string;
            reason?: string;
            /** @enum {string} */
            refundWay?: "ORIGINAL,OFFLINE";
            /** @enum {string} */
            serviceType?: "RETURN_GOODS,EXCHANGE_GOODS,RETURN_MONEY";
            skuId?: string;
        };
        AfterSaleLogVO: {
            createBy?: string;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            message?: string;
            operatorId?: string;
            operatorName?: string;
            operatorType?: string;
            sn?: string;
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
        AppointmentCheckoutDTO: {
            contactName?: string;
            contactPhone?: string;
            formAnswerJson?: string;
            serviceAddressSnapshot?: string;
            /** Format: double */
            serviceLatitude?: number;
            /** Format: double */
            serviceLongitude?: number;
            serviceMode: string;
            skuId: string;
            /** Format: date-time */
            slotDate: string;
            slotEndTime: string;
            slotStartTime: string;
            slotStockId: string;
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
        AppointmentSlotStockVO: {
            /** Format: int32 */
            availableQty?: number;
            /** Format: int32 */
            capacity?: number;
            id?: string;
            showRemainingQty?: boolean;
            skuId?: string;
            /** Format: date-time */
            slotDate?: string;
            slotEndTime?: string;
            slotStartTime?: string;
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
        AuthToken: {
            accessCode?: string;
            accessToken?: string;
            /** Format: int32 */
            expireIn?: number;
            openId?: string;
            refreshToken?: string;
            scope?: string;
            uid?: string;
            unionId?: string;
        };
        BargainActivityGoodsListVO: {
            goodsName?: string;
            id?: string;
            /** Format: double */
            purchasePrice?: number;
            /** Format: int32 */
            stock?: number;
            thumbnail?: string;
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
        BargainActivityGoodsVO: {
            goodsSku?: components["schemas"]["GoodsSkuBriefVO"];
            /** Format: double */
            purchasePrice?: number;
            /** Format: int32 */
            stock?: number;
        };
        BargainActivityLogQuery: {
            bargainActivityId?: string;
        };
        BargainActivityLogVO: {
            bargainActivityId?: string;
            bargainMemberFace?: string;
            bargainMemberId?: string;
            bargainMemberName?: string;
            /** Format: double */
            bargainPrice?: number;
            /** Format: date-time */
            createTime?: string;
            id?: string;
            /** Format: double */
            surplusPrice?: number;
        };
        BargainActivityQuery: {
            goodsName?: string;
        };
        BargainActivitySearchParams: {
            bargainActivityGoodsId?: string;
            bargainActivityId?: string;
            /** Format: int64 */
            endTime?: number;
            id?: string;
            promotionStatus?: string;
            scopeType?: string;
            /** Format: int64 */
            startTime?: number;
            status?: string;
            storeId?: string;
        };
        BargainActivityVO: {
            bargainActivityGoodsId?: string;
            /** Format: date-time */
            createTime?: string;
            goodsName?: string;
            help?: boolean;
            id?: string;
            launch?: boolean;
            memberId?: string;
            memberName?: string;
            pass?: boolean;
            /** Format: double */
            purchasePrice?: number;
            skuId?: string;
            status?: string;
            /** Format: double */
            surplusPrice?: number;
            thumbnail?: string;
        };
        Brand: {
            id?: string;
            logo: string;
            name: string;
        };
        CardKeyVO: {
            /** Format: date-time */
            allocatedTime?: string;
            cardNo?: string;
            cardSecret?: string;
            status?: string;
        };
        CartSkuVO: {
            bargainId?: string;
            /** @enum {string} */
            cartType?: "CART" | "BUY_NOW" | "VIRTUAL" | "GROUP_BUY" | "POINTS" | "BARGAIN";
            checked?: boolean;
            deliveryMethod?: string;
            distributionGoods?: components["schemas"]["DistributionGoods"];
            errorMessage?: string;
            goodsSku?: components["schemas"]["GoodsSku"];
            groupBuyId?: string;
            invalid?: boolean;
            isFreeFreight?: boolean;
            isShip?: boolean;
            /** Format: int32 */
            num?: number;
            /** Format: int64 */
            point?: number;
            pointsId?: string;
            priceDetailDTO?: components["schemas"]["PriceDetailDTO"];
            priceDetailVO?: components["schemas"]["PriceDetailVO"];
            promotionMap?: {
                [key: string]: unknown;
            };
            /** Format: double */
            purchasePrice?: number;
            sn?: string;
            storeId?: string;
            storeName?: string;
            /** Format: double */
            subTotal?: number;
            /** Format: double */
            utilPrice?: number;
        };
        CartVO: {
            canReceiveCoupon?: components["schemas"]["CouponVO"][];
            checked?: boolean;
            checkedSkuList?: components["schemas"]["CartSkuVO"][];
            couponList?: components["schemas"]["MemberCoupon"][];
            deliveryMethod?: string;
            fullDiscount?: components["schemas"]["FullDiscountVO"];
            fullDiscountList?: components["schemas"]["FullDiscountVO"][];
            fullDiscountSkuIds?: string[];
            giftCouponList?: string[];
            giftItemList?: components["schemas"]["FullDiscountGiftItem"][];
            giftList?: string[];
            /** Format: int32 */
            giftPoint?: number;
            /** Format: int32 */
            goodsNum?: number;
            isFull?: boolean;
            priceDetailDTO?: components["schemas"]["PriceDetailDTO"];
            priceDetailVO?: components["schemas"]["PriceDetailVO"];
            promotionNotice?: string;
            remark?: string;
            skuList?: components["schemas"]["CartSkuVO"][];
            sn?: string;
            storeId?: string;
            storeName?: string;
            /** Format: double */
            weight?: number;
        };
        CashierParam: {
            /** Format: int64 */
            autoCancel?: number;
            /** Format: date-time */
            createTime?: string;
            detail?: string;
            orderPromotionType?: string;
            orderSns?: string;
            /** Format: double */
            price?: number;
            support?: string[];
            title?: string;
            /** Format: double */
            walletValue?: number;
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
        ConnectAuthUser: {
            avatar?: string;
            blog?: string;
            company?: string;
            /** @enum {string} */
            connectEnum?: "WECHAT" | "WECHAT_PC" | "QQ" | "ALIPAY" | "WEIBO";
            email?: string;
            /** @enum {string} */
            gender?: "MALE" | "FEMALE" | "UNKNOWN";
            location?: string;
            nickname?: string;
            phone?: string;
            rawUserInfo?: {
                [key: string]: unknown;
            };
            remark?: string;
            /** @enum {string} */
            source?: "QQ" | "WEIBO" | "WECHAT" | "ALIPAY" | "APPLE";
            token?: components["schemas"]["AuthToken"];
            /** @enum {string} */
            type?: "H5" | "PC" | "WECHAT_MP" | "APP" | "UNKNOWN";
            username?: string;
            uuid?: string;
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
        CouponPackageVO: {
            activityName?: string;
            couponItems?: components["schemas"]["CouponActivityItemVO"][];
            /** Format: date-time */
            endTime?: string;
            hasReceived?: boolean;
            id?: string;
            promotionStatus?: string;
            /** Format: date-time */
            startTime?: string;
            /** Format: double */
            totalAmount?: number;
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
        DeductItem: {
            cardNo?: string;
            credentialId?: string;
            deductAmount?: number;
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
        DistributionBankCardAddDTO: {
            bankName: string;
            cardNo: string;
            holderName: string;
        };
        DistributionBankCardVO: {
            bankName?: string;
            cardNo?: string;
            /** Format: date-time */
            createTime?: string;
            distributionId?: string;
            holderName?: string;
            id?: string;
            isDefault?: boolean;
        };
        DistributionBuyerCustomerDetailVO: {
            averageOrderAmount?: number;
            id?: string;
            /** Format: date-time */
            lastTradeTime?: string;
            memberAvatar?: string;
            memberId?: string;
            memberMobile?: string;
            memberNickname?: string;
            /** Format: int64 */
            orderCount?: number;
            starred?: boolean;
            tradeAmount?: number;
        };
        DistributionBuyerCustomerPageVO: {
            /** Format: int64 */
            current?: number;
            records?: components["schemas"]["DistributionBuyerCustomerVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        DistributionBuyerCustomerQueryDTO: {
            /** Format: date-time */
            endTime?: string;
            filterType?: string;
            keyword?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            rangeType?: string;
            sort?: string;
            /** Format: date-time */
            startTime?: string;
        };
        DistributionBuyerCustomerVO: {
            /** Format: date-time */
            bindTime?: string;
            /** Format: date-time */
            expireAt?: string;
            id?: string;
            memberAvatar?: string;
            memberId?: string;
            memberMobile?: string;
            memberNickname?: string;
            relationEffective?: boolean;
            relationStatus?: string;
            relationStatusText?: string;
            starred?: boolean;
        };
        DistributionBuyerGradeListVO: {
            grades?: components["schemas"]["DistributionGrade"][];
            upgradeConditionVisible?: boolean;
        };
        DistributionBuyerOrderDetailVO: {
            commissionAmount?: number;
            commissionLabel?: string;
            /** Format: date-time */
            createTime?: string;
            deliverStatus?: string;
            deliveryMethod?: string;
            finalPrice?: number;
            goodsName?: string;
            image?: string;
            logisticsName?: string;
            logisticsNo?: string;
            memberName?: string;
            /** Format: int32 */
            num?: number;
            orderItemSn?: string;
            orderSn?: string;
            orderStatus?: string;
            orderType?: string;
            payStatus?: string;
            /** Format: date-time */
            paymentTime?: string;
            refunded?: boolean;
            /** Format: date-time */
            settleTime?: string;
            settlementStatusText?: string;
            /** @enum {string} */
            settlementStatusType?: "SETTLED,PENDING,NOT_SETTLE";
            specs?: string;
            /** Format: int32 */
            totalGoodsNum?: number;
            totalOrderPrice?: number;
        };
        DistributionBuyerOrderPageVO: {
            /** Format: int64 */
            current?: number;
            records?: components["schemas"]["DistributionBuyerOrderVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
            totalCommission?: number;
        };
        DistributionBuyerOrderQueryDTO: {
            /** Format: date-time */
            endTime?: string;
            keyword?: string;
            notConvert?: boolean;
            order?: string;
            orderType?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            rangeType?: string;
            sort?: string;
            /** Format: date-time */
            startTime?: string;
        };
        DistributionBuyerOrderVO: {
            commissionAmount?: number;
            /** Format: date-time */
            createTime?: string;
            finalPrice?: number;
            goodsName?: string;
            image?: string;
            memberName?: string;
            /** Format: int32 */
            num?: number;
            orderItemSn?: string;
            orderSn?: string;
            refunded?: boolean;
            /** Format: date-time */
            settleTime?: string;
            settlementStatusText?: string;
            /** @enum {string} */
            settlementStatusType?: "SETTLED,PENDING,NOT_SETTLE";
            specs?: string;
        };
        DistributionBuyerPerformanceQueryDTO: {
            /** Format: date-time */
            endTime?: string;
            rangeType?: string;
            /** Format: date-time */
            startTime?: string;
        };
        DistributionBuyerPerformanceVO: {
            directCommission?: number;
            directPending?: number;
            invitePending?: number;
            inviteReward?: number;
            pendingEarnings?: number;
            settledEarnings?: number;
            /** Format: int64 */
            totalCustomers?: number;
            totalEarnings?: number;
            /** Format: int64 */
            totalInvites?: number;
            /** Format: int64 */
            totalOrders?: number;
            totalSales?: number;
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
        DistributionFeaturedGoodsSetting: {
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
        DistributionGoods: {
            authRemark?: string;
            authStatus?: string;
            /** Format: double */
            commission: number;
            goodsId: string;
            goodsName?: string;
            /** Format: double */
            price?: number;
            skuId: string;
            storeId: string;
            storeName: string;
            thumbnail?: string;
        };
        DistributionGoodsPosterVO: {
            qrCode?: string;
            shareId?: string;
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
        DistributionGoodsShareVO: {
            defaultShareText?: string;
            goodsName?: string;
            goodsSellingPoint?: string;
            images?: string[];
            linkSource?: string;
            miniProgramLink?: string;
            /** Format: double */
            price?: number;
            sharePath?: string;
            thumbnail?: string;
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
        DistributionInviteCardVO: {
            backgroundImage?: string;
            distributionId?: string;
            inviteCode?: string;
            memberAvatar?: string;
            memberInfoVisible?: boolean;
            memberName?: string;
            sharePage?: string;
            shareScene?: string;
            slogan?: string;
            textColor?: string;
        };
        DistributionInvitePageVO: {
            /** Format: int64 */
            current?: number;
            records?: components["schemas"]["DistributionInviteeVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
            totalInviteReward?: number;
        };
        DistributionInviteeQueryDTO: {
            /** Format: date-time */
            endTime?: string;
            notConvert?: boolean;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            rangeType?: string;
            sort?: string;
            /** Format: date-time */
            startTime?: string;
        };
        DistributionInviteeVO: {
            childDistributionId?: string;
            /** Format: int32 */
            customerCount?: number;
            /** Format: date-time */
            effectiveTime?: string;
            gradeName?: string;
            inviteRewardAmount?: number;
            memberAvatar?: string;
            memberName?: string;
            /** Format: int32 */
            orderCount?: number;
            salesAmount?: number;
        };
        DistributionParentInfoVO: {
            parentDistributionId?: string;
            parentDistributorVisible?: boolean;
            parentNickname?: string;
        };
        DistributionPromotionPosterVO: {
            backgroundImage?: string;
            distributionId?: string;
            memberAvatar?: string;
            memberInfoVisible?: boolean;
            memberName?: string;
            sharePage?: string;
            shareScene?: string;
            slogan?: string;
            textColor?: string;
        };
        DistributionRecruitApplication: {
            /** Format: date-time */
            agreementAcceptTime?: string;
            agreementContent?: string;
            applicationStatus?: string;
            applyFormSnapshot?: string;
            applySource?: string;
            auditMode?: string;
            auditRemark?: string;
            /** Format: date-time */
            auditTime?: string;
            auditUserId?: string;
            boundDistributorId?: string;
            conditionSnapshot?: string;
            distributionId?: string;
            id?: string;
            memberId?: string;
            planId?: string;
            /** Format: int32 */
            planVersion?: number;
            recruitInviterId?: string;
            recruitToken?: string;
            rejectReason?: string;
        };
        DistributionRecruitApplicationVO: {
            /** Format: date-time */
            agreementAcceptTime?: string;
            applicationStatus?: string;
            applyFormSnapshot?: string;
            applySource?: string;
            auditMode?: string;
            auditRemark?: string;
            /** Format: date-time */
            auditTime?: string;
            auditUserId?: string;
            boundDistributorId?: string;
            conditionSnapshot?: string;
            /** Format: date-time */
            createTime?: string;
            distributionId?: string;
            id?: string;
            memberId?: string;
            planId?: string;
            /** Format: int32 */
            planVersion?: number;
            recruitInviterId?: string;
            recruitToken?: string;
            rejectReason?: string;
        };
        DistributionRecruitApplyDTO: {
            agreementAccepted?: boolean;
            formItems?: components["schemas"]["FormItem"][];
            recruitToken?: string;
        };
        DistributionRecruitConditionProgressVO: {
            /** Format: int32 */
            currentConsumeCount?: number;
            currentSelfPurchaseAmount?: number;
            joinConditionType?: string;
            /** Format: int32 */
            minConsumeCount?: number;
            minSelfPurchaseAmount?: number;
            purchaseGoodsSatisfied?: boolean;
            satisfied?: boolean;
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
        DistributionRecruitInviterVO: {
            distributionId?: string;
            memberAvatar?: string;
            memberName?: string;
        };
        DistributionRecruitPageVO: {
            currentApplication?: components["schemas"]["DistributionRecruitApplication"];
            distributionStatus?: string;
            fields?: components["schemas"]["DistributionRecruitFieldSetting"][];
            onlineEntryVisible?: boolean;
            plan?: components["schemas"]["DistributionRecruitSetting"];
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
        EvaluationNumberVO: {
            /** Format: int32 */
            all?: number;
            /** Format: int32 */
            good?: number;
            /** Format: int64 */
            haveImage?: number;
            /** Format: int32 */
            moderate?: number;
            /** Format: int32 */
            worse?: number;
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
        ExperienceRuleProgressListVO: {
            description?: string;
            items?: components["schemas"]["ExperienceRuleProgressVO"][];
        };
        ExperienceRuleProgressVO: {
            completed?: boolean;
            /** Format: int64 */
            gainedExperience?: number;
            /** Format: int32 */
            maxValue?: number;
            ruleKey?: string;
            ruleName?: string;
            /** Format: int32 */
            value?: number;
        };
        Feedback: {
            context: string;
            images?: string;
            mobile?: string;
            /** @enum {string} */
            type?: "FUNCTION,OPTIMIZE,OTHER";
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
        FormItem: {
            fieldId?: string;
            fieldValue?: string;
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
        GiftCardCashBindDTO: {
            cardNo: string;
            cardSecret: string;
        };
        GiftCardCashMemberCardSearchParams: {
            memberCardStatus?: string;
        };
        GiftCardCashMemberCardVO: {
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
            giftCardName?: string;
            id?: string;
            issueBatchId?: string;
            memberCardStatus?: string;
            memberId?: string;
            /** Format: int32 */
            pickupCount?: number;
            pickupMode?: string;
            pickupTradeSn?: string;
            status?: string;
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
        GoodsRelatedInfo: {
            brands?: components["schemas"]["SelectorOptions"][];
            categories?: components["schemas"]["SelectorOptions"][];
            paramOptions?: components["schemas"]["ParamOptions"][];
        };
        GoodsSearchDTO: {
            brandId?: string;
            categoryId?: string;
            currentGoodsId?: string;
            goodsType?: string;
            ids?: string;
            keyword?: string;
            nameIds?: string[];
            neGoodsType?: string;
            neSalesModel?: string;
            price?: string;
            promotionType?: string;
            promotionsId?: string;
            prop?: string;
            recommend?: boolean;
            salesModel?: string;
            storeCatId?: string;
            storeId?: string;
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
        GroupBuyMemberVO: {
            face?: string;
            /** Format: int64 */
            groupNum?: number;
            /** Format: int64 */
            groupedNum?: number;
            memberId?: string;
            memberName?: string;
            nickName?: string;
            orderSn?: string;
            /** Format: int64 */
            toBeGroupedNum?: number;
        };
        GroupBuyShareVO: {
            groupBuyMemberVOS?: components["schemas"]["GroupBuyMemberVO"][];
            promotionGoods?: components["schemas"]["PromotionGoods"];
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
        IPageBargainActivityGoodsListVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["BargainActivityGoodsListVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageBargainActivityLogVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["BargainActivityLogVO"][];
            /** Format: int64 */
            size?: number;
            /** Format: int64 */
            total?: number;
        };
        IPageBargainActivityVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["BargainActivityVO"][];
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
        IPageGiftCardCashMemberCardVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["GiftCardCashMemberCardVO"][];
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
        IPageMemberEvaluationVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["MemberEvaluationVO"][];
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
        IPageStorePublicVO: {
            /** Format: int64 */
            current?: number;
            /**
             * Format: int64
             * @deprecated
             */
            pages?: number;
            records?: components["schemas"]["StorePublicVO"][];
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
        ISqlSegment: {
            sqlSegment?: string;
        };
        ImUserDetailVO: {
            face?: string;
            id?: string;
            nickName?: string;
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
        LivePollingDataVO: {
            goodsList?: components["schemas"]["LiveGoodsVO"][];
            liveCoupon?: components["schemas"]["LiveCouponVO"][];
            liveCouponReceives?: components["schemas"]["MemberCouponVO"][];
            liveDetail?: components["schemas"]["LiveRoomVO"];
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
        LiveRoomDetailVO: {
            /** Format: int64 */
            actualViewNumber?: number;
            authFlag?: boolean;
            /** Format: int32 */
            commentPeopleNumber?: number;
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
            liveIntroduce?: string;
            liveStatus?: string;
            /** Format: int32 */
            orderCount?: number;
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
        MemberAddress: {
            alias?: string;
            consigneeAddressIdPath: string;
            consigneeAddressPath: string;
            detail: string;
            id?: string;
            isDefault?: boolean;
            lat?: string;
            lon?: string;
            mobile?: string;
            name: string;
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
        MemberCouponDTO: {
            memberCoupon?: components["schemas"]["MemberCoupon"];
            skuDetail?: {
                [key: string]: number;
            };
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
        MemberCurrentBenefitVO: {
            benefits?: components["schemas"]["MemberBenefit"][];
            /** Format: int64 */
            experience?: number;
            grade?: components["schemas"]["MemberGrade"];
            gradeId?: string;
            highestGrade?: boolean;
            nextGrade?: components["schemas"]["MemberGrade"];
            /** Format: int64 */
            remainingExperience?: number;
            /** Format: int32 */
            upgradeProgress?: number;
        };
        MemberEditDTO: {
            address?: string;
            /** Format: date-time */
            birthday?: string;
            face?: string;
            nickName: string;
            region?: string;
            regionId?: string;
            /** Format: int32 */
            sex: number;
        };
        MemberEvaluationDTO: {
            content: string;
            /** Format: int32 */
            deliveryScore?: number;
            /** Format: int32 */
            descriptionScore?: number;
            goodsId: string;
            grade: string;
            images?: string;
            orderItemSn: string;
            /** Format: int32 */
            serviceScore?: number;
            skuId: string;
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
        MemberPointsHistoryVO: {
            /** Format: int64 */
            point?: number;
            /** Format: int64 */
            totalPoint?: number;
        };
        MemberReceiptAddVO: {
            /** Format: int32 */
            isDefault?: number;
            receiptContent?: string;
            receiptTitle?: string;
            receiptType?: string;
            taxpayerId?: string;
        };
        MemberReceiptVO: {
            memberId?: string;
            memberName?: string;
            receiptType?: string;
        };
        MemberSignVO: {
            /** Format: date-time */
            createTime?: string;
            /** Format: int32 */
            day?: number;
            id?: string;
            memberId?: string;
            memberName?: string;
            /** Format: int32 */
            signDay?: number;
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
        MergeSegments: {
            groupBy?: components["schemas"]["ISqlSegment"][];
            having?: components["schemas"]["ISqlSegment"][];
            normal?: components["schemas"]["ISqlSegment"][];
            orderBy?: components["schemas"]["ISqlSegment"][];
            sqlSegment?: string;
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
        OrderComplaintDTO: {
            complainTopic: string;
            content: string;
            goodsId: string;
            images?: string;
            orderSn: string;
            skuId: string;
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
        OrderVO: {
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
            orderItems?: components["schemas"]["OrderItem"][];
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
        PageDataVO: {
            pageData?: string;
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
        ParamOptions: {
            key?: string;
            values?: string[];
        };
        PayParam: {
            clientType: string;
            /** @enum {string} */
            orderType: "TRADE,ORDER,RECHARGE,PAID_MEMBER";
            sn: string;
            walletPassword?: string;
        };
        PaymentSuccessPageVO: {
            /** Format: double */
            amount?: number;
            goods?: components["schemas"]["GoodsSku"][];
            goodsTitle?: string;
            paymentMethod?: string;
            promotion?: components["schemas"]["Promotion"];
            status?: string;
        };
        PickupCardDetailVO: {
            credentialId?: string;
            giftCardName?: string;
            goods?: components["schemas"]["PickupCardSkuVO"][];
            /** Format: int32 */
            pickupCount?: number;
            pickupMode?: string;
            tradeSn?: string;
        };
        PickupCardPreviewVO: {
            cashPayAmount?: number;
            freightAmount?: number;
            /** Format: int32 */
            skuCount?: number;
        };
        PickupCardRedeemDTO: {
            addressId: string;
            client?: string;
            credentialId: string;
            skuIds: string[];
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
        PriceDetailVO: {
            /** Format: double */
            discountPrice?: number;
            /** Format: double */
            finalePrice?: number;
            /** Format: double */
            freight?: number;
            /** Format: double */
            originalPrice?: number;
            /** Format: int64 */
            payPoint?: number;
        };
        Promotion: {
            goodsId?: string;
            image?: string;
            targetId?: string;
            targetName?: string;
            targetType?: string;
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
        ReceiptVO: {
            bankAccount?: string;
            bankName?: string;
            companyAddress?: string;
            companyName?: string;
            companyPhone?: string;
            invoiceAddress?: string;
            personalName?: string;
            receiptContent?: string;
            receiptEmail?: string;
            receiptPhone?: string;
            receiptTitle?: string;
            /** @enum {string} */
            receiptType?: "电子普通发票" | "增值税专用发票";
            taxpayerId?: string;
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
        ResultMessageAfterSaleApplyVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AfterSaleApplyVO"];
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
        ResultMessageAppointmentGoodsExtVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AppointmentGoodsExtVO"];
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
        ResultMessageBargainActivityGoodsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["BargainActivityGoodsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageBargainActivityLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["BargainActivityLogVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageBargainActivityVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["BargainActivityVO"];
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
        ResultMessageCashierParam: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["CashierParam"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageCouponPackageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["CouponPackageVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionBankCardVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionBankCardVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionBuyerCustomerDetailVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionBuyerCustomerDetailVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionBuyerCustomerPageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionBuyerCustomerPageVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionBuyerGradeListVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionBuyerGradeListVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionBuyerOrderDetailVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionBuyerOrderDetailVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionBuyerOrderPageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionBuyerOrderPageVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionBuyerPerformanceVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionBuyerPerformanceVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionFeaturedGoodsSetting: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionFeaturedGoodsSetting"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionGoodsPosterVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionGoodsPosterVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionGoodsShareVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionGoodsShareVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionInviteCardVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionInviteCardVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionInvitePageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionInvitePageVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionParentInfoVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionParentInfoVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionPromotionPosterVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionPromotionPosterVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionRecruitApplicationVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionRecruitApplicationVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionRecruitConditionProgressVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionRecruitConditionProgressVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionRecruitInviterVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionRecruitInviterVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageDistributionRecruitPageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionRecruitPageVO"];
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
        ResultMessageEvaluationNumberVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["EvaluationNumberVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageExperienceRuleProgressListVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["ExperienceRuleProgressListVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageGoodsRelatedInfo: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GoodsRelatedInfo"];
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
        ResultMessageGroupBuyShareVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GroupBuyShareVO"];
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
        ResultMessageIPageArticleVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageArticleVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageBargainActivityGoodsListVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageBargainActivityGoodsListVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageBargainActivityLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageBargainActivityLogVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageBargainActivityVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageBargainActivityVO"];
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
        ResultMessageIPageDistributionCashVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDistributionCashVO"];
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
        ResultMessageIPageDistributionWalletLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageDistributionWalletLogVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageGiftCardCashMemberCardVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGiftCardCashMemberCardVO"];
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
        ResultMessageIPageGoodsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageGoodsVO"];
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
        ResultMessageIPageMemberAddressVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberAddressVO"];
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
        ResultMessageIPageMemberEvaluationVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberEvaluationVO"];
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
        ResultMessageIPageMemberPointsHistoryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageMemberPointsHistoryVO"];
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
        ResultMessageIPageStoreAddressVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageStoreAddressVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageIPageStorePublicVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageStorePublicVO"];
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
        ResultMessageIPageWalletLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["IPageWalletLogVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageImUserDetailVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["ImUserDetailVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListAfterSaleLogVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AfterSaleLogVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListAfterSaleReasonVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AfterSaleReasonVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListAppointmentSlotStockVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["AppointmentSlotStockVO"][];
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
        ResultMessageListCategoryVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["CategoryVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListDistributionBankCardVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionBankCardVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListDistributionFeaturedGoodsItemVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["DistributionFeaturedGoodsItemVO"][];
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
        ResultMessageListGroupBuyMemberVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["GroupBuyMemberVO"][];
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
        ResultMessageListLogisticsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["LogisticsVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListMemberCouponVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberCouponVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListMemberGradeDetailVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberGradeDetailVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListMemberSignVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberSignVO"][];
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
        ResultMessageListSeckillGoodsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["SeckillGoodsVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListSeckillTimelineVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["SeckillTimelineVO"][];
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
        ResultMessageListString: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: string[];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListWechatMPMessageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["WechatMPMessageVO"][];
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
        ResultMessageLivePollingDataVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["LivePollingDataVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageLiveRoomDetailVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["LiveRoomDetailVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageLiveUserVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["LiveUserVO"];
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
        ResultMessageMemberAddressVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberAddressVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberCouponVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberCouponVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberCurrentBenefitVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberCurrentBenefitVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageMemberEvaluationDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberEvaluationDTO"];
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
        ResultMessageMemberMessageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["MemberMessageVO"];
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
        ResultMessageOrderReceiptDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["OrderReceiptDTO"];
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
        ResultMessagePageDataVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["PageDataVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessagePaymentSuccessPageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["PaymentSuccessPageVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessagePickupCardDetailVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["PickupCardDetailVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessagePickupCardPreviewVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["PickupCardPreviewVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessagePointsGoodsVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["PointsGoodsVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageRechargeVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["RechargeVO"];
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
        ResultMessageStoreBasicInfoVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreBasicInfoVO"];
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
        ResultMessageStoreOtherVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StoreOtherVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageStorePublicVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["StorePublicVO"];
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
        ResultMessageToken: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["Token"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageTradeDTO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["TradeDTO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageWechatOfficialAccountSettingVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["WechatOfficialAccountSettingVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageWechatTransferInfoVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["WechatTransferInfoVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        SeckillGoodsVO: {
            goodsId?: string;
            goodsImage?: string;
            goodsName?: string;
            /** Format: double */
            originalPrice?: number;
            /** Format: int32 */
            point?: number;
            /** Format: double */
            price?: number;
            /** Format: int32 */
            quantity?: number;
            /** Format: int32 */
            salesNum?: number;
            seckillId?: string;
            skuId?: string;
            storeId?: string;
            /** Format: int32 */
            timeLine?: number;
        };
        SeckillTimelineVO: {
            /** Format: int64 */
            distanceStartTime?: number;
            seckillGoodsList?: components["schemas"]["SeckillGoodsVO"][];
            /** Format: int64 */
            startTime?: number;
            /** Format: int32 */
            timeLine?: number;
        };
        SelectorOptions: {
            name?: string;
            otherOptions?: components["schemas"]["SelectorOptions"][];
            url?: string;
            value?: string;
        };
        SpecValueVO: {
            specImage?: string[];
            specName?: string;
            /** Format: int32 */
            specType?: number;
            specValue?: string;
        };
        StoreAddress: {
            address?: string;
            addressName: string;
            center: string;
            id?: string;
            mobile?: string;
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
        StoreBankDTO: {
            settlementBankAccountName: string;
            settlementBankAccountNum: string;
            settlementBankBranchName: string;
            settlementBankJointName: string;
            settlementBankLicencePhoto: string;
        };
        StoreBasicInfoVO: {
            /** Format: int32 */
            collectionNum?: number;
            companyAddressPath?: string;
            /** Format: int32 */
            goodsNum?: number;
            merchantEuid?: string;
            mobilePageData?: string;
            pageShow?: string;
            pcPageData?: string;
            selfOperated?: string;
            storeDesc?: string;
            storeDisable?: string;
            storeId?: string;
            storeLogo?: string;
            storeName?: string;
            yzfMpSign?: string;
            yzfSign?: string;
        };
        StoreCompanyDTO: {
            companyAddress: string;
            companyAddressIdPath?: string;
            companyAddressPath?: string;
            /** Format: email */
            companyEmail?: string;
            companyName: string;
            companyPhone?: string;
            /** Format: int32 */
            employeeNum?: number;
            legalId: string;
            legalName: string;
            legalPhoto: string;
            licencePhoto: string;
            licenseNum?: string;
            linkName: string;
            linkPhone: string;
            /** Format: double */
            registeredCapital?: number;
            scope?: string;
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
        StoreOtherInfoDTO: {
            goodsManagementCategory: string;
            storeAddressDetail: string;
            storeAddressIdPath: string;
            storeAddressPath: string;
            storeCenter: string;
            storeDesc: string;
            storeLogo?: string;
            storeName: string;
        };
        StoreOtherVO: {
            companyAddress?: string;
            companyAddressPath?: string;
            companyName?: string;
            /** Format: int32 */
            employeeNum?: number;
            licencePhoto?: string;
            scope?: string;
        };
        StorePublicVO: {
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
            pageShow?: boolean;
            selfOperated?: boolean;
            selfPickFlag?: boolean;
            /** Format: double */
            serviceScore?: number;
            storeAddressDetail?: string;
            storeAddressPath?: string;
            storeCenter?: string;
            storeDesc?: string;
            storeDisable?: string;
            storeLogo?: string;
            storeName?: string;
        };
        StoreRemarkDTO: {
            remark?: string;
            storeId?: string;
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
        Token: {
            accessToken?: string;
            refreshToken?: string;
        };
        TradeDTO: {
            appointmentCheckout?: components["schemas"]["AppointmentCheckoutDTO"];
            canUseCoupons?: components["schemas"]["MemberCoupon"][];
            canUseGiftCards?: components["schemas"]["GiftCardCashMemberCardVO"][];
            cantUseCoupons?: components["schemas"]["MemberCouponVO"][];
            cartList?: components["schemas"]["CartVO"][];
            /** @enum {string} */
            cartTypeEnum?: "CART" | "BUY_NOW" | "VIRTUAL" | "GROUP_BUY" | "POINTS" | "BARGAIN";
            cashPayTotal?: number;
            clientType?: string;
            distributionId?: string;
            giftCardDeductItems?: components["schemas"]["DeductItem"][];
            giftCardDeductTotal?: number;
            memberAddress?: components["schemas"]["MemberAddress"];
            memberId?: string;
            memberName?: string;
            needReceipt?: boolean;
            notSupportFreight?: components["schemas"]["CartSkuVO"][];
            orderVO?: components["schemas"]["OrderVO"][];
            parentOrderSn?: string;
            pickupCardId?: string;
            platformCoupon?: components["schemas"]["MemberCouponDTO"];
            priceDetailDTO?: components["schemas"]["PriceDetailDTO"];
            priceDetailVO?: components["schemas"]["PriceDetailVO"];
            receiptVO?: components["schemas"]["ReceiptVO"];
            selectedGiftCardIds?: string[];
            skuList?: components["schemas"]["CartSkuVO"][];
            skuPromotionDetail?: {
                [key: string]: string;
            };
            sn?: string;
            storeAddress?: components["schemas"]["StoreAddress"];
            storeCoupons?: {
                [key: string]: components["schemas"]["MemberCouponDTO"];
            };
            storeRemark?: components["schemas"]["StoreRemarkDTO"][];
        };
        TradeParams: {
            client?: string;
            parentOrderSn?: string;
            remark?: components["schemas"]["StoreRemarkDTO"][];
            way?: string;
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
        WechatMPLoginParams: {
            code?: string;
            encryptedData?: string;
            image?: string;
            iv?: string;
            nickName?: string;
            uuid?: string;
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
        WechatOfficialAccountSettingVO: {
            accountName?: string;
            articleUrl?: string;
            bound?: boolean;
            enabled?: boolean;
        };
        WechatTransferInfoVO: {
            appId?: string;
            mchId?: string;
            wechatPackage?: string;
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
    bindCheckout: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["AppointmentCheckoutDTO"];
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
            400: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getBuyerOrderDetail: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    listSlots: {
        parameters: {
            query: {
                skuId: string;
                slotDate: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListAppointmentSlotStockVO"];
                };
            };
            400: {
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
                recommend: number;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getLiveInfo: {
        parameters: {
            query: {
                roomId: number;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    categoryPageSetting: {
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
            400: {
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
            400: {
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
            400: {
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
            400: {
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
            400: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
                    "*/*": components["schemas"]["ResultMessageListDistributionBankCardVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    add_3: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DistributionBankCardAddDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionBankCardVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    setDefault: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    casHistory: {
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
                    "*/*": components["schemas"]["ResultMessageIPageDistributionCashVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    cash: {
        parameters: {
            query: {
                price: number;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    walletLog: {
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
                    "*/*": components["schemas"]["ResultMessageIPageDistributionWalletLogVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getDistribution: {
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
                    "*/*": components["schemas"]["ResultMessageDistributionVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    bindingDistribution: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                distributionId: string;
            };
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    customers: {
        parameters: {
            query: {
                query: components["schemas"]["DistributionBuyerCustomerQueryDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionBuyerCustomerPageVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    customerDetail: {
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
                    "*/*": components["schemas"]["ResultMessageDistributionBuyerCustomerDetailVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    updateCustomerStarred: {
        parameters: {
            query: {
                starred: boolean;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    gradeList: {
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
                    "*/*": components["schemas"]["ResultMessageDistributionBuyerGradeListVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    inviteCard: {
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
                    "*/*": components["schemas"]["ResultMessageDistributionInviteCardVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    invitees: {
        parameters: {
            query: {
                query: components["schemas"]["DistributionInviteeQueryDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionInvitePageVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    parentInfo: {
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
                    "*/*": components["schemas"]["ResultMessageDistributionParentInfoVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    performance: {
        parameters: {
            query: {
                query: components["schemas"]["DistributionBuyerPerformanceQueryDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionBuyerPerformanceVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    promotionPoster: {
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
                    "*/*": components["schemas"]["ResultMessageDistributionPromotionPosterVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    recruitApply: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DistributionRecruitApplyDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionRecruitApplicationVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    recruitInviter: {
        parameters: {
            query: {
                distributionId: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionRecruitInviterVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    recruitPage: {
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
                    "*/*": components["schemas"]["ResultMessageDistributionRecruitPageVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    savePendingRecruitToken: {
        parameters: {
            query: {
                recruitToken: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    recruitProgress: {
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
                    "*/*": components["schemas"]["ResultMessageDistributionRecruitConditionProgressVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    shareVisit: {
        parameters: {
            query: {
                distributionId: string;
                goodsId: string;
                shareId?: string;
                skuId: string;
            };
            header?: never;
            path?: never;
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
            400: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    featuredGoods: {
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
                    "*/*": components["schemas"]["ResultMessageListDistributionFeaturedGoodsItemVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    posterContext: {
        parameters: {
            query: {
                distributionId: string;
                goodsId: string;
                skuId: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionGoodsPosterVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    goodsSetting: {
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
                    "*/*": components["schemas"]["ResultMessageDistributionFeaturedGoodsSetting"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    shareContext: {
        parameters: {
            query: {
                distributionId: string;
                goodsId: string;
                skuId: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionGoodsShareVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    buyerOrders: {
        parameters: {
            query: {
                query: components["schemas"]["DistributionBuyerOrderQueryDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionBuyerOrderPageVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    buyerOrderDetail: {
        parameters: {
            query: {
                orderItemSn: string;
                orderType?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageDistributionBuyerOrderDetailVO"];
                };
            };
            400: {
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
            400: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_12: {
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
                    "*/*": components["schemas"]["ResultMessageGoodsVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getGoodsHotWords: {
        parameters: {
            query: {
                count: number;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListString"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    searchGoods: {
        parameters: {
            query: {
                goodsSearchParams: components["schemas"]["GoodsSearchDTO"];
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
                    "*/*": components["schemas"]["ResultMessageIPageGoodsIndexVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    searchGoodsRelated: {
        parameters: {
            query: {
                goodsSearchParams: components["schemas"]["GoodsSearchDTO"];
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
                    "*/*": components["schemas"]["ResultMessageGoodsRelatedInfo"];
                };
            };
            400: {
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
                    "*/*": components["schemas"]["ResultMessageListGoodsSkuVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    sendMessage: {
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
            400: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_9: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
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
                    "*/*": components["schemas"]["ResultMessageLiveRoomDetailVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    viewUser: {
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
                    "*/*": components["schemas"]["ResultMessageLiveUserVO"];
                };
            };
            400: {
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
                    "*/*": components["schemas"]["ResultMessageIPageMemberAddressVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getDefaultShippingAddress: {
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
                    "*/*": components["schemas"]["ResultMessageMemberAddressVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getShippingAddress: {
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
                    "*/*": components["schemas"]["ResultMessageMemberAddressVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    current_2: {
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
                    "*/*": components["schemas"]["ResultMessageMemberCurrentBenefitVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    goodsList_1: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    addGoodsCollection_1: {
        parameters: {
            query?: {
                num?: string;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    deleteGoodsCollection_1: {
        parameters: {
            query?: {
                num?: string;
                type?: string;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    isCollection_1: {
        parameters: {
            query?: {
                type?: string;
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
                    "*/*": components["schemas"]["ResultMessageBoolean"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    queryMineEvaluation: {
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
                    "*/*": components["schemas"]["ResultMessageIPageMemberEvaluationVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    save_3: {
        parameters: {
            query: {
                memberEvaluationDTO: components["schemas"]["MemberEvaluationDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberEvaluationDTO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
                    "*/*": components["schemas"]["ResultMessageMemberEvaluationVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    queryEvaluationNumber: {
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
                    "*/*": components["schemas"]["ResultMessageEvaluationNumberVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    queryGoodsEvaluation: {
        parameters: {
            query: {
                evaluationQueryParams: components["schemas"]["EvaluationQueryParams"];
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
                    "*/*": components["schemas"]["ResultMessageIPageMemberEvaluationVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_8: {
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
            400: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getFootprintNum: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getMemberHistory: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    current_1: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                ruleKey: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
                    "*/*": components["schemas"]["ResultMessageListMemberGradeDetailVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    rules: {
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
                    "*/*": components["schemas"]["ResultMessageExperienceRuleProgressListVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_7: {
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
                    "*/*": components["schemas"]["ResultMessageIPageMemberPointsHistoryVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getMemberPointsHistoryVO: {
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
                    "*/*": components["schemas"]["ResultMessageMemberPointsHistoryVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    current: {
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
            400: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    buy: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    order: {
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
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    cancel_3: {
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
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    quotes: {
        parameters: {
            query: {
                skuIds: string[];
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    goodsList: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    addGoodsCollection: {
        parameters: {
            query?: {
                num?: string;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    deleteGoodsCollection: {
        parameters: {
            query?: {
                num?: string;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    isCollection: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_6: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getWechatTransferInfo: {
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
                    "*/*": components["schemas"]["ResultMessageWechatTransferInfoVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    memberSign: {
        parameters: {
            query: {
                time: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListMemberSignVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    memberSign_1: {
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
                    "*/*": components["schemas"]["ResultMessageBoolean"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    page_4: {
        parameters: {
            query: {
                memberMessageQueryVO: components["schemas"]["MemberMessageQueryVO"];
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
                    "*/*": components["schemas"]["ResultMessageIPageMemberMessageVO"];
                };
            };
            400: {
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
            query: {
                messageId: string;
            };
            header?: never;
            path: {
                message_id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberMessageVO"];
                };
            };
            400: {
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
            query: {
                messageId: string;
            };
            header?: never;
            path: {
                message_id: string;
            };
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    deleteMessage_1: {
        parameters: {
            query: {
                messageId: string;
            };
            header?: never;
            path: {
                message_id: string;
            };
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
            400: {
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
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageWechatOfficialAccountSettingVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    applyAfterSaleInfo: {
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
                    "*/*": components["schemas"]["ResultMessageAfterSaleApplyVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    cancel_2: {
        parameters: {
            query?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delivery: {
        parameters: {
            query: {
                logisticsId: string;
                logisticsNo: string;
                mDeliverTime: string;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getAfterSaleReason: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                serviceType: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListAfterSaleReasonVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getAfterSaleLog: {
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
                    "*/*": components["schemas"]["ResultMessageListAfterSaleLogVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    get_9: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_5: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    save_2: {
        parameters: {
            query: {
                afterSaleDTO: components["schemas"]["AfterSaleDTO"];
                orderItemSn: string;
            };
            header?: never;
            path?: never;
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
            400: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    add_2: {
        parameters: {
            query: {
                orderComplaintDTO: components["schemas"]["OrderComplaintDTO"];
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
            400: {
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
                    "*/*": components["schemas"]["ResultMessageOrderComplaintVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getMapTraces: {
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
            400: {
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
            400: {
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
            400: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    invoice: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    detail_2: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    deleteOrder: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    cancel_1: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    receiving: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    appVersion: {
        parameters: {
            query: {
                pageVO: components["schemas"]["PageVO"];
            };
            header?: never;
            path: {
                appType: string;
            };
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getAppVersion: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                appType: string;
            };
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_4: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getArticleCategoryList: {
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
            400: {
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
                    "*/*": components["schemas"]["ResultMessageArticleVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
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
            query: {
                feedback: components["schemas"]["Feedback"];
            };
            header?: never;
            path?: never;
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
            400: {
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
                    "*/*": components["schemas"]["ResultMessageListLogisticsVO"];
                };
            };
            400: {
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
            query: {
                pageDataDTO: components["schemas"]["PageDataDTO"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessagePageDataVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getPage_1: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getIndex: {
        parameters: {
            query: {
                clientType: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessagePageDataVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getSpecial: {
        parameters: {
            query: {
                body: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getShopPage: {
        parameters: {
            query: {
                clientType: string;
                storeId: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessagePageDataVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    h5CallbackCheck: {
        parameters: {
            query?: {
                echostr?: string;
                nonce?: string;
                signature?: string;
                timestamp?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "text/plain;charset=UTF-8": string;
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    h5Callback: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: {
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
                    "application/xml;charset=UTF-8": string;
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    h5QrCode: {
        parameters: {
            query?: {
                expireSeconds?: number;
                scene?: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    unionIDBind: {
        parameters: {
            query: {
                type: string;
                unionID: string;
            };
            header?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    bindList: {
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
                    "*/*": components["schemas"]["ResultMessageListString"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    unionIDBind_1: {
        parameters: {
            query: {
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
                content?: never;
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    unionLogin: {
        parameters: {
            query?: never;
            header: {
                uuid: string;
            };
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["ConnectAuthUser"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageToken"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    webAuthorize: {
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
                    "*/*": components["schemas"]["ResultMessageString"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    callBackResult: {
        parameters: {
            query: {
                state: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    autoLogin_1: {
        parameters: {
            query: {
                params: components["schemas"]["WechatMPLoginParams"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    qrcode: {
        parameters: {
            query: {
                page: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    unlimited: {
        parameters: {
            query: {
                page: string;
                scene: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getScene: {
        parameters: {
            query: {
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
                    "*/*": components["schemas"]["ResultMessageString"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    autoLogin: {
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
                    "*/*": components["schemas"]["ResultMessageListWechatMPMessageVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    appSConfirm: {
        parameters: {
            query: {
                code: number;
                token: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    appScanner: {
        parameters: {
            query: {
                token: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    bindMobile: {
        parameters: {
            query: {
                code: string;
                mobile: string;
                walletPassword?: string;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    canInitPassword: {
        parameters: {
            query: {
                newPassword: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    cancellation: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    editOwn: {
        parameters: {
            query: {
                memberEditDTO: components["schemas"]["MemberEditDTO"];
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getImUser: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getImUserDetail: {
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
                    "*/*": components["schemas"]["ResultMessageImUserDetailVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    initPassword: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    createPcSession: {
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
            400: {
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
            400: {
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
                code: string;
                mobilePhone: string;
                password: string;
                shareCode?: string;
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
            400: {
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
                    "*/*": components["schemas"]["ResultMessageMemberVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    resetByMobile: {
        parameters: {
            query: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    loginWithSession: {
        parameters: {
            query: {
                beforeSessionStatus: number;
            };
            header?: never;
            path: {
                token: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": Record<string, never>;
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    shareMall: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getRegisterShareCode: {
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
            400: {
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
            400: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    callback: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                paymentMethod: string;
            };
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    callback_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                paymentMethod: string;
            };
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    notify_2: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                paymentMethod: string;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    notify_3: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                paymentMethod: string;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    payment: {
        parameters: {
            query: {
                payParam: components["schemas"]["PayParam"];
            };
            header?: never;
            path: {
                paymentClient: string;
                paymentMethod: string;
            };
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    payWithBody: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                paymentClient: string;
                paymentMethod: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["PayParam"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    paymentResult: {
        parameters: {
            query: {
                payParam: components["schemas"]["PayParam"];
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    paymentParams: {
        parameters: {
            query: {
                client?: string;
                payParam: components["schemas"]["PayParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageCashierParam"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    transferNotifyUrl: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                paymentMethod: string;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    transferNotifyUrl_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                paymentMethod: string;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    notify: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                paymentMethod: string;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    notify_1: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                paymentMethod: string;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    page_3: {
        parameters: {
            query: {
                payParam: components["schemas"]["PayParam"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessagePaymentSuccessPageVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    bargainActivityGoodsPage: {
        parameters: {
            query: {
                bargainActivityGoodsParams: components["schemas"]["BargainActivityGoodsParams"];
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
                    "*/*": components["schemas"]["ResultMessageIPageBargainActivityGoodsListVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    launchBargainActivity: {
        parameters: {
            query: {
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
                    "*/*": components["schemas"]["ResultMessageBargainActivityLogVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getPointsGoodsPage_2: {
        parameters: {
            query: {
                bargainActivityQuery: components["schemas"]["BargainActivityQuery"];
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
                    "*/*": components["schemas"]["ResultMessageIPageBargainActivityVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getBargainActivity: {
        parameters: {
            query: {
                bargainActivitySearchParams: components["schemas"]["BargainActivitySearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBargainActivityVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getBargainActivityLog: {
        parameters: {
            query: {
                bargainActivityLogQuery: components["schemas"]["BargainActivityLogQuery"];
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
                    "*/*": components["schemas"]["ResultMessageIPageBargainActivityLogVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    helpBargain: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                bargainActivityId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageBargainActivityLogVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getBargainActivityGoods: {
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
                    "*/*": components["schemas"]["ResultMessageBargainActivityGoodsVO"];
                };
            };
            400: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    activity: {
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
                    "*/*": components["schemas"]["ResultMessageListMemberCouponVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getCouponsByCanUse: {
        parameters: {
            query: {
                pageVo: components["schemas"]["PageVO"];
                param: components["schemas"]["MemberCouponSearchParams"];
                totalPrice: number;
            };
            header?: never;
            path?: never;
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
            400: {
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
                    "*/*": components["schemas"]["ResultMessageMemberCouponVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getCoupons: {
        parameters: {
            query: {
                pageVo: components["schemas"]["PageVO"];
                param: components["schemas"]["MemberCouponSearchParams"];
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getMemberCouponsNum: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    receiveCouponPackage: {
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
                    "*/*": components["schemas"]["ResultMessageListMemberCouponVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getCouponPackageDetail: {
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
                    "*/*": components["schemas"]["ResultMessageCouponPackageVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    receiveLiveCoupon: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                couponId: string;
                liveRoomId: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageMemberCouponVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    receiveCoupon: {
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
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    pageMemberCards: {
        parameters: {
            query: {
                page: components["schemas"]["PageVO"];
                params: components["schemas"]["GiftCardCashMemberCardSearchParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageIPageGiftCardCashMemberCardVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    bindMemberCard: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["GiftCardCashBindDTO"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    activateMemberCard: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                memberCardId: string;
            };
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getGroupBuyCategory: {
        parameters: {
            query: {
                categoryPath: string;
                goodsName: string;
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
                    "*/*": components["schemas"]["ResultMessageIPagePromotionGoodsDTO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    share: {
        parameters: {
            query: {
                parentOrderSn: string;
                skuId: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageGroupBuyShareVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getGroupBuyMember: {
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
                    "*/*": components["schemas"]["ResultMessageListGroupBuyMemberVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    chances: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    draw: {
        parameters: {
            query: {
                requestId: string;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    preview: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["PickupCardRedeemDTO"];
            };
        };
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessagePickupCardPreviewVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    redeem: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["PickupCardRedeemDTO"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
                    "*/*": components["schemas"]["ResultMessagePickupCardDetailVO"];
                };
            };
            400: {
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
            400: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getPointsGoodsPage_1: {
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
                    "*/*": components["schemas"]["ResultMessagePointsGoodsVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getSeckillTime: {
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
                    "*/*": components["schemas"]["ResultMessageListSeckillTimelineVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getSeckillGoods: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                timeline: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListSeckillGoodsVO"];
                };
            };
            400: {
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
            query: {
                pageVo: components["schemas"]["PageVO"];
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
                    "*/*": components["schemas"]["ResultMessageIPageStoreAddressVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
                    "*/*": components["schemas"]["ResultMessageStoreAddressVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getByPage_2: {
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
                    "*/*": components["schemas"]["ResultMessageIPageStorePublicVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    apply: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    applyFirstStep_2: {
        parameters: {
            query: {
                storeCompanyDTO: components["schemas"]["StoreCompanyDTO"];
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    applyFirstStep_1: {
        parameters: {
            query: {
                storeBankDTO: components["schemas"]["StoreBankDTO"];
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    applyFirstStep: {
        parameters: {
            query: {
                storeOtherInfoDTO: components["schemas"]["StoreOtherInfoDTO"];
            };
            header?: never;
            path?: never;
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
            400: {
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
                    "*/*": components["schemas"]["ResultMessageStoreBasicInfoVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    licencePhoto: {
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
                    "*/*": components["schemas"]["ResultMessageStoreOtherVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    storeGoodsLabel: {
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
                    "*/*": components["schemas"]["ResultMessageListStoreGoodsLabelVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getStoreUser: {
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
                    "*/*": components["schemas"]["ResultMessageStorePublicVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getStoreUserDetail: {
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
                    "*/*": components["schemas"]["ResultMessageStorePublicVO"];
                };
            };
            400: {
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
                cartType: string;
                num: number;
                skuId: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    clean: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    cartAll: {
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
                    "*/*": components["schemas"]["ResultMessageTradeDTO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    cartChecked: {
        parameters: {
            query: {
                way: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageTradeDTO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    cartCount: {
        parameters: {
            query?: {
                checked?: boolean;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    cartCouponNum: {
        parameters: {
            query: {
                way: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    crateTrade: {
        parameters: {
            query: {
                tradeParams: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["TradeParams"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    selectCoupon: {
        parameters: {
            query: {
                memberCouponId: string;
                used: boolean;
                way: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    selectGiftCard: {
        parameters: {
            query: {
                credentialId: string;
                used: boolean;
                way: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    selectReceipt: {
        parameters: {
            query: {
                receiptVO: components["schemas"]["ReceiptVO"];
                way: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    shippingAddress: {
        parameters: {
            query: {
                shippingAddressId: string;
                way: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    shippingMethod: {
        parameters: {
            query: {
                shippingMethod: string;
                way: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    shippingMethodList: {
        parameters: {
            query: {
                way: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    updateAll: {
        parameters: {
            query: {
                checked: boolean;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    updateChecked: {
        parameters: {
            query: {
                checked: boolean;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    update_1: {
        parameters: {
            query: {
                num: number;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    delete: {
        parameters: {
            query: {
                skuIds: string[];
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    updateStoreAll: {
        parameters: {
            query: {
                checked: boolean;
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
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    shippingSelfPickAddress: {
        parameters: {
            query: {
                storeAddressId: string;
                way: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    save: {
        parameters: {
            query: {
                receipt: components["schemas"]["Receipt"];
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getDetail: {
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    create: {
        parameters: {
            query: {
                price: number;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageRechargeVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
                    "*/*": components["schemas"]["ResultMessageIPageWalletLogVO"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    page_1: {
        parameters: {
            query: {
                memberReceiptVO: components["schemas"]["MemberReceiptVO"];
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
            400: {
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
                memberReceiptAddVO: components["schemas"]["MemberReceiptAddVO"];
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    update: {
        parameters: {
            query: {
                memberReceiptAddVO: components["schemas"]["MemberReceiptAddVO"];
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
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
            400: {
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
                    "*/*": components["schemas"]["ResultMessageIPageRechargeVO"];
                };
            };
            400: {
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
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    checkPassword: {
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
                    "*/*": components["schemas"]["ResultMessageBoolean"];
                };
            };
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    setPassword: {
        parameters: {
            query: {
                password: string;
                smsCode: string;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    updatePassword: {
        parameters: {
            query: {
                newPassword: string;
                oldPassword: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    withdrawal: {
        parameters: {
            query: {
                connectNumber: string;
                price: number;
                realName: string;
                walletPassword?: string;
            };
            header?: never;
            path?: never;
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
            400: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    minPrice: {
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
            400: {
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
