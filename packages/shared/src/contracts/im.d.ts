/**
 * 本文件由 scripts/gen-api-contracts.mjs 从 docs/openapi/*.json 生成，不要手改。
 *
 * 重新生成：pnpm api:types
 * 校验最新：pnpm api:types:check（CI 会跑）
 */

export interface paths {
    "/im/message": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["historyMessage"];
        put?: never;
        post: operations["save"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/im/message/clean/unred": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put: operations["cleanUnreadMessage"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/im/message/image": {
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
    "/im/message/newMessage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["hasNewMessage"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/im/message/unreadMessage": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getUnreadMessageCount"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/im/message/{ids}": {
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
    "/im/message/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get"];
        put: operations["update_1"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/im/talk/by/user/{userId}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getByUser"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/im/talk/list": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getUserTalkList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/im/talk/store/list": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getStoreTalkList"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/im/talk/top": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["top"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/im/talk/user/{uid}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getUser"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/im/talk/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["get_1"];
        put?: never;
        post?: never;
        delete: operations["disable"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/seat/setting": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSetting"];
        put: operations["update"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/store/seat/setting/list": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get: operations["getSeats"];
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
        IMTalkQueryParams: {
            name1?: string;
            name2?: string;
            userId1?: string;
            userId2?: string;
            userName?: string;
        };
        ImMessage: {
            fromUser?: string;
            id?: string;
            isRead?: boolean;
            /** @enum {string} */
            messageType?: "MESSAGE" | "PICTURE" | "VOICE" | "GOODS" | "ORDER" | "VIDEO";
            talkId?: string;
            text?: string;
            toUser?: string;
        };
        ImMessageVO: {
            /** Format: date-time */
            createTime?: string;
            fromUser?: string;
            id?: string;
            isRead?: boolean;
            /** @enum {string} */
            messageType?: "MESSAGE" | "PICTURE" | "VOICE" | "GOODS" | "ORDER" | "VIDEO";
            talkId?: string;
            text?: string;
            toUser?: string;
        };
        ImTalkVO: {
            disable?: boolean;
            face?: string;
            id?: string;
            lastMessageType?: string;
            lastTalkMessage?: string;
            name?: string;
            storeFlag?: boolean;
            top?: boolean;
            /** Format: int64 */
            unread?: number;
            userId?: string;
        };
        MessageQueryParams: {
            lastMessageId?: string;
            notConvert?: boolean;
            /** Format: int32 */
            num?: number;
            order?: string;
            /** Format: int32 */
            pageNumber?: number;
            /** Format: int32 */
            pageSize?: number;
            sort?: string;
            talkId?: string;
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
        ResultMessageImMessageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["ImMessageVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageImTalkVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["ImTalkVO"];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListImMessageVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["ImMessageVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListImTalkVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["ImTalkVO"][];
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageListSeatVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["SeatVO"][];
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
        ResultMessageObject: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: unknown;
            success?: boolean;
            /** Format: int64 */
            timestamp?: number;
        };
        ResultMessageSeatSettingVO: {
            /** Format: int32 */
            code?: number;
            message?: string;
            result?: components["schemas"]["SeatSettingVO"];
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
        SeatSetting: {
            id?: string;
            longTermAutoReply?: string;
            outLineAutoReply?: string;
            tenantId?: string;
            welcome?: string;
        };
        SeatSettingVO: {
            id?: string;
            longTermAutoReply?: string;
            outLineAutoReply?: string;
            tenantId?: string;
            welcome?: string;
        };
        SeatVO: {
            disabled?: boolean;
            face?: string;
            id?: string;
            mobile?: string;
            nickName?: string;
            onlineStatus?: string;
            tenantId?: string;
            username?: string;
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
    historyMessage: {
        parameters: {
            query: {
                messageQueryParams: components["schemas"]["MessageQueryParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListImMessageVO"];
                };
            };
        };
    };
    save: {
        parameters: {
            query: {
                imMessage: components["schemas"]["ImMessage"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageImMessageVO"];
                };
            };
        };
    };
    cleanUnreadMessage: {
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
    upload: {
        parameters: {
            query: {
                talkId: string;
            };
            header: {
                accessToken: string;
            };
            path?: never;
            cookie?: never;
        };
        requestBody?: {
            content: {
                "application/json": {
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
    hasNewMessage: {
        parameters: {
            query: {
                accessToken: string;
            };
            header?: never;
            path?: never;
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
    getUnreadMessageCount: {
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
                    "*/*": components["schemas"]["ResultMessageImMessageVO"];
                };
            };
        };
    };
    update_1: {
        parameters: {
            query: {
                imMessage: components["schemas"]["ImMessage"];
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
                    "*/*": components["schemas"]["ResultMessageImMessageVO"];
                };
            };
        };
    };
    getByUser: {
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
                    "*/*": components["schemas"]["ResultMessageImTalkVO"];
                };
            };
        };
    };
    getUserTalkList: {
        parameters: {
            query: {
                imTalkQueryParams: components["schemas"]["IMTalkQueryParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListImTalkVO"];
                };
            };
        };
    };
    getStoreTalkList: {
        parameters: {
            query: {
                imTalkQueryParams: components["schemas"]["IMTalkQueryParams"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageListImTalkVO"];
                };
            };
        };
    };
    top: {
        parameters: {
            query: {
                id: string;
                top: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageObject"];
                };
            };
        };
    };
    getUser: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                uid: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "*/*": components["schemas"]["ResultMessageImTalkVO"];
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
                    "*/*": components["schemas"]["ResultMessageImTalkVO"];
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
    getSetting: {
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
                    "*/*": components["schemas"]["ResultMessageSeatSettingVO"];
                };
            };
        };
    };
    update: {
        parameters: {
            query: {
                seatSetting: components["schemas"]["SeatSetting"];
            };
            header?: never;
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
    getSeats: {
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
                    "*/*": components["schemas"]["ResultMessageListSeatVO"];
                };
            };
        };
    };
}
