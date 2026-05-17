<#import "../layout/base.ftl" as layout>
<@layout.base title=material.title>
    <#if message??><div class="alert alert-success">${message}</div></#if>
    <#if error??><div class="alert alert-danger">${error}</div></#if>

    <div class="forum-box">
        <div class="forum-header">
            <div class="forum-title">${material.title}</div>
            <div class="forum-meta">
                Тип: ${material.materialType} | Скачиваний: ${material.downloadsCount}
                | Рейтинг: <span id="avgRating">${(avgRating!0)?string("0.0")}</span>
            </div>
        </div>
        <div class="forum-body">
            <p>${material.description!""}</p>
            <#if material.materialType == "VIDEO_LINK">
                <a href="${material.filePath}" target="_blank" class="btn btn-primary">Открыть видео</a>
            <#else>
                <a href="${contextPath}/materials/${material.id}/download" class="btn btn-primary">Скачать</a>
            </#if>
            <#if user?? && user.id == material.authorId>
                <form method="post" action="${contextPath}/materials/${material.id}/delete" style="display:inline">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    <button class="btn btn-danger" type="submit">Удалить</button>
                </form>
            </#if>
        </div>
    </div>

    <h3>Отзывы</h3>
    <div id="reviewList">
        <#list reviews as r>
            <div class="review">
                <strong>${r.reviewerName}</strong> — ${r.rating}/5
                <p>${r.comment!""}</p>
            </div>
        </#list>
    </div>

    <#if user??>
        <h3>Оставить отзыв</h3>
        <form id="reviewForm" data-material-id="${material.id}">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <label>Оценка:
                <select name="rating">
                    <#list 1..5 as i><option value="${i}">${i}</option></#list>
                </select>
            </label>
            <textarea name="comment" placeholder="Комментарий"></textarea>
            <button class="btn btn-primary" type="submit">Отправить</button>
            <div id="reviewError" class="alert alert-danger" style="display:none"></div>
        </form>
    </#if>

    <script src="${contextPath}/js/reviews.js"></script>
</@layout.base>