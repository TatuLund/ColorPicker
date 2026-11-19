package org.vaadin.addons.tatu;

import com.vaadin.flow.component.Focusable;
import com.vaadin.flow.component.HasHelper;
import com.vaadin.flow.component.HasLabel;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.HasTheme;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.shared.HasThemeVariant;
import com.vaadin.flow.component.shared.HasTooltip;
import com.vaadin.flow.data.binder.ValidationResult;
import com.vaadin.flow.dom.ThemeList;

import tools.jackson.databind.node.ArrayNode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.vaadin.addons.tatu.ColorPicker.CaptionMode;
import org.vaadin.addons.tatu.ColorPicker.ColorPreset;
import org.vaadin.addons.tatu.ColorPicker.InputMode;

public class ColorPickerTest {

    @Test
    public void setPresets_propertyIsSet() {
        ColorPicker colorPicker = new ColorPicker();
        colorPicker
                .setPresets(Arrays.asList(new ColorPreset("#00ff00", "Color 1"),
                        new ColorPreset("#ff0000", "Color 2")));
        ArrayNode presetsJson = (ArrayNode) colorPicker.getElement()
                .getPropertyRaw("presets");
        assertEquals(2, presetsJson.size(), "Array should have 2 items");
        var colorJson = presetsJson.get(0);
        assertEquals("#00ff00", colorJson.get("color").asString(),
                "Color is not correct");
        assertEquals("Color 1", colorJson.get("caption").asString(),
                "Caption is not correct");
        colorJson = presetsJson.get(1);
        assertEquals("#ff0000", colorJson.get("color").asString(),
                "Color is not correct");
        assertEquals("Color 2", colorJson.get("caption").asString(),
                "Caption is not correct");
    }

    @Test
    public void setValue_nullWorks() {
        ColorPicker colorPicker = new ColorPicker();
        colorPicker.setValue(null);
        assertEquals(null, colorPicker.getValue());
    }

    @Test
    public void setValue_valueChangeIsTriggered() {
        ColorPicker colorPicker = new ColorPicker();
        AtomicInteger count = new AtomicInteger(0);
        colorPicker.addValueChangeListener(event -> {
            count.addAndGet(1);
            assertEquals("#ffffff", event.getValue(), "Value is not #ffffff");
        });
        colorPicker.setValue("#ffffff");
        assertEquals(1, count.get(), "Value change was not triggered");
        assertEquals("#ffffff", colorPicker.getValue(), "Value is not #ffffff");
    }

    @Test
    public void colorPicker_setValue_wrongFormat() {
        ColorPicker colorPicker = new ColorPicker();
        assertThrows(IllegalArgumentException.class,
                () -> colorPicker.setValue("blue"));
    }

    @Test
    public void colorPicker_setPreset_null() {
        ColorPicker colorPicker = new ColorPicker();
        assertThrows(NullPointerException.class,
                () -> colorPicker.setPresets(null));
    }

    @Test
    public void colorPreset_setValue_wrongFormat() {
        assertThrows(IllegalArgumentException.class,
                () -> new ColorPreset("blue", "Blue"));
    }

    @Test
    public void colorPreset_setValue_null() {
        assertThrows(NullPointerException.class,
                () -> new ColorPreset(null, null));
    }

    @Test
    public void addThemeVariant_themeNamesContainsThemeVariant() {
        ColorPicker colorPicker = new ColorPicker();
        colorPicker.addThemeVariants(ColorPickerVariant.LUMO_SMALL);

        ThemeList themeNames = colorPicker.getThemeNames();
        assertTrue(themeNames
                .contains(ColorPickerVariant.LUMO_SMALL.getVariantName()));
    }

    @Test
    public void addThemeVariant_removeThemeVariant_themeNamesDoesNotContainThemeVariant() {
        ColorPicker colorPicker = new ColorPicker();
        colorPicker.addThemeVariants(ColorPickerVariant.LUMO_SMALL);
        colorPicker.addThemeVariants(ColorPickerVariant.COMPACT);
        ThemeList themeNames = colorPicker.getThemeNames();
        assertTrue(themeNames
                .contains(ColorPickerVariant.LUMO_SMALL.getVariantName()));
        themeNames = colorPicker.getThemeNames();
        assertTrue(themeNames
                .contains(ColorPickerVariant.COMPACT.getVariantName()));
        colorPicker.removeThemeVariants(ColorPickerVariant.LUMO_SMALL);

        themeNames = colorPicker.getThemeNames();
        assertFalse(themeNames
                .contains(ColorPickerVariant.LUMO_SMALL.getVariantName()));
        assertTrue(themeNames
                .contains(ColorPickerVariant.COMPACT.getVariantName()));
    }

    @Test
    public void noCssInputPropertySet() {
        ColorPicker colorPicker = new ColorPicker();
        colorPicker.setInputMode(InputMode.NOCSSINPUT);
        assertTrue(colorPicker.getElement().getProperty("nocssinput") != null);
        colorPicker.setInputMode(InputMode.PRESETANDCSS);
        assertTrue(colorPicker.getElement().getProperty("nocssinput") == null);
    }

    @Test
    public void invalidPropertySet() {
        ColorPicker colorPicker = new ColorPicker();
        colorPicker.setInvalid(true);
        assertTrue(colorPicker.isInvalid());
        colorPicker.setInvalid(false);
        assertFalse(colorPicker.isInvalid());
    }

    @Test
    public void errorMessageSet() {
        ColorPicker colorPicker = new ColorPicker();
        colorPicker.setErrorMessage("This is an error");
        assertEquals("This is an error", colorPicker.getErrorMessage());
        colorPicker.setErrorMessage(null);
        assertEquals(null, colorPicker.getErrorMessage());
    }

    @Test
    public void colorPickerSerializable() throws IOException {
        ColorPicker colorPicker = new ColorPicker();
        new ObjectOutputStream(new ByteArrayOutputStream())
                .writeObject(colorPicker);
    }

    @Test
    public void colorPresetSerializable() throws IOException {
        ColorPreset preset = new ColorPreset("#00ff00", "Color 1");
        new ObjectOutputStream(new ByteArrayOutputStream()).writeObject(preset);
    }

    @Test
    public void colorInvalid() {
        ColorPicker colorPicker = new ColorPicker();
        ValidationResult status = colorPicker.getDefaultValidator().apply(null,
                null);
        assertFalse(status.isError());
        colorPicker.setInvalid(true);
        status = colorPicker.getDefaultValidator().apply(null, null);
        assertTrue(status.isError());
    }

    @Test
    public void assertImplementedInterfaces() {
        ColorPicker colorPicker = new ColorPicker();
        assertTrue(colorPicker instanceof HasTooltip);
        assertTrue(colorPicker instanceof Focusable);
        assertTrue(colorPicker instanceof HasValue);
        assertTrue(colorPicker instanceof HasThemeVariant);
        assertTrue(colorPicker instanceof HasTheme);
        assertTrue(colorPicker instanceof HasHelper);
        assertTrue(colorPicker instanceof HasSize);
        assertTrue(colorPicker instanceof HasLabel);
        assertTrue(colorPicker instanceof HasValidation);
    }

    @Test
    public void colorPresetSanitized() {
        ColorPreset preset = new ColorPreset("#ffffff",
                "<b><img src=1 onerror=alert(document.domain)>Color 3</b>",
                CaptionMode.HTML);
        assertEquals("<b><img>Color 3</b>", preset.getCaption());
    }
}