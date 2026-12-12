package dev.znecby.stellar_evolution.recipe.data;

/**
 * 配方的 JSON 解析错误：消息里带配方 id，加载器把它收集成「跳过 + 日志」而不是让服务器崩掉。
 */
public final class RecipeJsonException extends RuntimeException {
    public RecipeJsonException(String message) {
        super(message);
    }

    public RecipeJsonException(String message, Throwable cause) {
        super(message, cause);
    }
}
