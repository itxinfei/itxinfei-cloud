{
  "title": "${config.menuName?js_string}",
  "operation": "Operation",
  "field": {
<#list config.bizColumns as column>
    "${column.javaField}": "${column.label?js_string}"<#if column_has_next>,</#if>
</#list>
  }
}
