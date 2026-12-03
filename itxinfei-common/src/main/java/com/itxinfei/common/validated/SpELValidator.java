package com.itxinfei.common.validated;

import cn.hutool.core.text.CharSequenceUtil;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.expression.ParseException;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import com.itxinfei.core.util.support.ItxinfeiSpelExpressionParser;

public class SpELValidator implements ConstraintValidator<SpEL, String> {

    private final SpelExpressionParser parser = new ItxinfeiSpelExpressionParser();

    @Override
    public void initialize(SpEL annotation) {
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // 如果为空，默认不校验，即校验通过
        if (CharSequenceUtil.isEmpty(value)) {
            return true;
        }

        // 校验
        try {
            parser.parseExpression(value);
            return true;
        } catch (ParseException e){
            return false;
        }
    }

}
