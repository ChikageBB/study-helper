<#import "../layout/base.ftl" as layout>

<@layout.base title="${subject.name}">

    <div class="breadcrumbs">
        <a href="${contextPath}/">Главная</a> <span>→</span>
        <a href="${contextPath}/subjects">Дисциплины</a> <span>→</span>
        ${subject.name}
    </div>

    <div class="forum-box">
        <div class="forum-header">
            <div class="forum-title">📘 ${subject.name}</div>
            <div class="forum-meta">
                <#if subject.faculty??>Факультет: ${subject.faculty}</#if>
                <#if subject.semester??> | Семестр: ${subject.semester}</#if>
            </div>
        </div>

        <div class="forum-body">
            <#if subject.description??>
                <h3>Описание дисциплины</h3>
                <p style="line-height: 1.8;">${subject.description}</p>
            </#if>

            <table style="margin-top: 1.5rem; border: none;">
                <tr>
                    <td style="font-weight: bold; width: 200px; border: none;">Дата добавления:</td>
                    <td style="border: none;">${subject.createdAt}</td>
                </tr>
            </table>
        </div>
    </div>

    <h2>📝 Вопросы по этой дисциплине</h2>

    <#if request?? && requests?size gt 0>
        <#list requests as s>
            <div class="forum-box" style="margin-bottom: 1rem">
                <div class="forum-header">
                    <div class="forum-title">
                        <a href="${contextPath}/requests/${r.id}">${r.title}</a>
                    </div>
                    <div class="forum-meta">
                        Автор: ${r.authorName!"—"} |
                        Статус: ${r.status} |
                        ${(r.createdAt)!""}
                    </div>
                </div>
                <div class="forum-body">
                    <p>${(r.description)!""?truncate(200)}</p>
                </div>
            </div>
        </#list>
    <#else>
        <div class="alert alert-info">Пока нет вопросов по этой дисциплине</div>
    </#if>

    <h2>📚 Учебные материалы</h2>
    <div class="alert alert-info">
        <strong>Информация:</strong> Здесь будут отображаться учебные материалы по этой дисциплине
    </div>
    <#if materials?? && materials?size gt 0>
        <#list materials as m>
            <div class ="forum-box" style="margin-bottom: 1rem">
                <div class="forum-header">
                    <div class="forum-title">
                        <a href="${contextPath}/materials/${m.id}">${m.title}</a>
                    </div>
                    <div class="forum-meta">
                        Автор: ${m.authorName} |
                        Тип: ${m.materialType} |
                        Скачиваний: ${m.downloadsCount!0}
                    </div>
                </div>
                <#if m.description??>
                    <div class="forum-body">
                        <p>${m.description}</p>
                    </div>
                </#if>
            </div>
        </#list>
    <#else>
        <div class="alert alert-info">Пока нет материалов по этой дисциплине</div>
    </#if>

    <div style="margin-top: 2rem;">
        <a href="${contextPath}/subjects" class="btn btn-secondary">← Вернуться к списку дисциплин</a>
    </div>

</@layout.base>