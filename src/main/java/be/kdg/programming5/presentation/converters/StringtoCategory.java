package be.kdg.programming5.presentation.converters;


import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import be.kdg.programming5.domain.Category;

@Component
public class StringtoCategory implements Converter<String, Category> {

    @Override
    public Category convert(String source) {
        if (source == null || source.isBlank()) return null;
        return Category.valueOf(source.toUpperCase());
    }
}
