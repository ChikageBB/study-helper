package ru.itis.studyhelper.converter;


import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ru.itis.studyhelper.model.Material;

@Component
public class StringToMaterialTypeConverter implements Converter<String, Material.MaterialType> {
    @Override
    public Material.MaterialType convert(String source) {
        if (source.isBlank()) return null;
        return Material.MaterialType.valueOf(source.trim().toUpperCase());
    }
}
