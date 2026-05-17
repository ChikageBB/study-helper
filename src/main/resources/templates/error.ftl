<#import "layout/base.ftl" as layout>
<@layout.base title=(title!"Ошибка")>
    <div class="forum-box">
        <div class="forum-header">
            <div class="forum-title">⚠️ ${title!"Ошибка"}</div>
        </div>
        <div class="forum-body">
            <#if (status)??>
                <p><strong>Код ошибки:</strong> ${status}</p>
            </#if>
            <p>${message!"Что-то пошло не так"}</p>
            <#if (path)??>
                <p class="text-muted text-small">Путь: ${path}</p>
            </#if>
            <a href="${contextPath!''}/" class="btn btn-primary">На главную</a>
        </div>
    </div>
</@layout.base>