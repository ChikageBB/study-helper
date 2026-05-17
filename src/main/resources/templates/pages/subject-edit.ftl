<#import "../layout/base.ftl" as layout>
<@layout.base title="Редактирование предмета">
    <#if error??><div class="alert alert-danger">${error}</div></#if>

    <div class="forum-box">
        <div class="forum-header">
            <div class="forum-title">Редактирование предмета</div>
        </div>
        <div class="forum-body">
            <form method="post" action="${contextPath}/subjects/${subject.id}/edit">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

                <div class="form-group">
                    <label for="name">Название</label>
                    <input type="text" id="name" name="name"
                           value="${(subjectForm.name)!subject.name}" required maxlength="255"/>
                    <#if (errors.name)??><span class="error">${errors.name}</span></#if>
                </div>

                <div class="form-group">
                    <label for="description">Описание</label>
                    <textarea id="description" name="description" rows="5">${(subjectForm.description)!subject.description!""}</textarea>
                </div>

                <div class="form-group">
                    <label for="faculty">Факультет</label>
                    <input type="text" id="faculty" name="faculty"
                           value="${(subjectForm.faculty)!subject.faculty!""}"/>
                </div>

                <div class="form-group">
                    <label for="semester">Семестр</label>
                    <input type="number" id="semester" name="semester"
                           value="${(subjectForm.semester)!subject.semester!""}" min="1" max="12"/>
                </div>

                <button type="submit" class="btn btn-primary">Сохранить</button>
                <a href="${contextPath}/subjects/${subject.id}" class="btn btn-secondary">Отмена</a>
            </form>
        </div>
    </div>
</@layout.base>