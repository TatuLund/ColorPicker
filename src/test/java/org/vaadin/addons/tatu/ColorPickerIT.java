package org.vaadin.addons.tatu;

import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.vaadin.flow.component.button.testbench.ButtonElement;
import com.vaadin.flow.component.checkbox.testbench.CheckboxGroupElement;
import com.vaadin.flow.component.combobox.testbench.ComboBoxElement;
import com.vaadin.flow.component.customfield.testbench.CustomFieldElement;
import com.vaadin.flow.component.notification.testbench.NotificationElement;
import com.vaadin.testbench.BrowserTest;
import com.vaadin.testbench.TestBenchElement;
import com.vaadin.testbench.screenshot.ImageFileUtil;

@Execution(ExecutionMode.SAME_THREAD)
public class ColorPickerIT extends AbstractViewTest {

    ColorPickerElement colorPicker;
    CustomFieldElement field;
    CheckboxGroupElement options;
    CheckboxGroupElement variants;
    boolean sleep = false;
    String browser = "chrome";

    public ColorPickerIT() {
        super("");
    }

    @BeforeEach
    public void init() {
        colorPicker = $(ColorPickerElement.class).single();
        field = colorPicker.getFieldWrapper();
        options = $(CheckboxGroupElement.class).id("options");
        variants = $(CheckboxGroupElement.class).id("variants");
    }

    @BrowserTest
    public void componentWorks() {
        Assertions.assertTrue(
                colorPicker.$(TestBenchElement.class).all().size() > 0);
        TestBenchElement picker = colorPicker.getPicker();
        Assertions.assertEquals("color", picker.getDomAttribute("type"),
                "Input is not a color picker");
    }

    @BrowserTest
    public void themeAttributeGetsPropagated() {
        colorPicker.setProperty("theme", "theme");
        Assertions.assertEquals("theme",
                colorPicker.getComboBox().getDomAttribute("theme"));
        Assertions.assertEquals("theme",
                colorPicker.getPicker().getDomAttribute("theme"));
        Assertions.assertEquals("theme",
                colorPicker.getFieldWrapper().getDomAttribute("theme"));
    }

    @BrowserTest
    public void disabledAttributeGetsPropagated() {
        options.selectByText("Disabled");
        Assertions.assertEquals("true",
                colorPicker.getComboBox().getDomAttribute("disabled"));
        Assertions.assertEquals("true",
                colorPicker.getPicker().getDomAttribute("disabled"));
        Assertions.assertEquals("true",
                colorPicker.getFieldWrapper().getDomAttribute("disabled"));

        clear();
        Assertions.assertFalse(
                colorPicker.getComboBox().getPropertyBoolean("disabled"));
        Assertions.assertFalse(
                colorPicker.getPicker().getPropertyBoolean("disabled"));
        Assertions.assertNull(field.getDomAttribute("disabled"));

        colorPicker.selectPreset("Color 2");
        Assertions.assertEquals("#ff0000",
                colorPicker.getPicker().getPropertyString("value"));
    }

    @BrowserTest
    public void invalidAttributeGetsPropagated() {
        options.selectByText("Invalid");
        Assertions.assertEquals("true",
                colorPicker.getComboBox().getDomAttribute("invalid"));
        Assertions.assertEquals("true",
                colorPicker.getPicker().getDomAttribute("invalid"));
        Assertions.assertEquals("true",
                colorPicker.getFieldWrapper().getDomAttribute("invalid"));
        clear();
        Assertions.assertNull(
                colorPicker.getComboBox().getDomAttribute("invalid"));
        Assertions
                .assertNull(colorPicker.getPicker().getDomAttribute("invalid"));
        Assertions.assertNull(
                colorPicker.getFieldWrapper().getDomAttribute("invalid"));
    }

    @BrowserTest
    public void requiredAttributeGetsPropagated() {
        options.selectByText("Required");
        Assertions.assertEquals("true",
                colorPicker.getFieldWrapper().getDomAttribute("required"));
        clear();
        Assertions.assertEquals(null,
                colorPicker.getFieldWrapper().getDomAttribute("required"));
    }

    @BrowserTest
    public void presetWorks() {
        colorPicker.selectPreset("Color 1");
        NotificationElement notification = $(NotificationElement.class).last();
        Assertions.assertEquals("#00ff00", notification.getText(),
                "Color was not set");
        Assertions.assertEquals("#00ff00",
                colorPicker.getPicker().getPropertyString("value"),
                "Color value was not propagated to picker");
        colorPicker.setProperty("nocssinput", true);
        colorPicker.selectPreset("Color 2");
        notification = $(NotificationElement.class).last();
        Assertions.assertEquals("#ff0000", notification.getText(),
                "Color was not set");
        Assertions.assertEquals("#ff0000",
                colorPicker.getPicker().getPropertyString("value"),
                "Color value was not propagated to picker");
        colorPicker.focus();
        colorPicker.sendKeys("Color 1");
        colorPicker.sendKeys(Keys.TAB);
        notification = $(NotificationElement.class).last();
        Assertions.assertEquals("#00ff00", notification.getText(),
                "Color was not set");
    }

    @BrowserTest
    public void presetNotSelectedWhenDisabled() {
        options.selectByText("Disabled");
        colorPicker.selectPreset("Color 2");
        WebElement events = findElement(By.id("events"));
        Assertions.assertEquals("", events.getText(),
                "No event should be triggered");
    }

    @BrowserTest
    public void cssInputWorksByName() {
        colorPicker.focus();
        colorPicker.sendKeys("blue");
        colorPicker.sendKeys(Keys.TAB);
        NotificationElement notification = $(NotificationElement.class).last();
        Assertions.assertEquals("#0000ff", notification.getText(),
                "Color was not converted correctly");
        Assertions.assertEquals("#0000ff",
                colorPicker.getPicker().getPropertyString("value"),
                "Color value was not propagated to picker");
        Assertions.assertEquals("",
                colorPicker.getComboBox().getInputElementValue(),
                "Input element should be emptied");
        colorPicker.focus();
        colorPicker.sendKeys("blue");
        colorPicker.sendKeys(Keys.TAB);
        WebElement events = findElement(By.id("events"));
        Assertions.assertEquals("1", events.getText(),
                "New input with same value should not trigger new value change event");
    }

    @BrowserTest
    public void noClearAndConvertToHex() {
        colorPicker.setProperty("noclear", true);
        options.selectByText("Value");
        Assertions.assertEquals("#ffffff",
                colorPicker.getComboBox().getInputElementValue(),
                "Input element should not be emptied");

        colorPicker.clear();
        colorPicker.sendKeys("blue");
        colorPicker.sendKeys(Keys.TAB);
        Assertions.assertEquals("#0000ff",
                colorPicker.getComboBox().getInputElementValue(),
                "Input element should not be emptied");

        colorPicker.focus();
        colorPicker.selectPreset("Color 2");
        Assertions.assertEquals("#ff0000",
                colorPicker.getComboBox().getInputElementValue(),
                "Input element should not be emptied");
    }

    @BrowserTest
    public void disabledinput() {
        options.selectByText("Disabled");
        colorPicker.focus();
        Assertions.assertThrows(ElementNotInteractableException.class,
                () -> colorPicker.sendKeys("brown"),
                "Expected ElementNotInteractableException to be thrown");
    }

    @BrowserTest
    public void cssInputWorksByRGB() {
        colorPicker.focus();
        colorPicker.sendKeys("rgb(0,255,255)");
        colorPicker.sendKeys(Keys.TAB);
        NotificationElement notification = $(NotificationElement.class).last();
        Assertions.assertEquals("#00ffff", notification.getText(),
                "Color was not converted correctly");
        Assertions.assertEquals("#00ffff", notification.getText(),
                "Color was not converted correctly");
        Assertions.assertEquals("#00ffff",
                colorPicker.getPicker().getPropertyString("value"),
                "Color value was not propagated to picker");
        Assertions.assertEquals("",
                colorPicker.getComboBox().getInputElementValue(),
                "Input element should be emptied");
        WebElement events = findElement(By.id("events"));
        options.selectByText("Read only");
        colorPicker.focus();
        colorPicker.sendKeys("blue");
        colorPicker.sendKeys(Keys.TAB);
        Assertions.assertEquals("1", events.getText(),
                "New input in readonly should not trigger event");
    }

    @BrowserTest
    public void cssInputWorksByHSL() {
        colorPicker.focus();
        colorPicker.sendKeys("hsl(89, 43%, 51%)");
        colorPicker.sendKeys(Keys.TAB);
        NotificationElement notification = $(NotificationElement.class).last();
        Assertions.assertEquals("#84b84c", notification.getText(),
                "Color was not converted correctly");
        Assertions.assertEquals("#84b84c",
                colorPicker.getPicker().getPropertyString("value"),
                "Color value was not propagated to picker");
        Assertions.assertEquals("",
                colorPicker.getComboBox().getInputElementValue(),
                "Input element should be emptied");
        WebElement events = findElement(By.id("events"));
        colorPicker.setProperty("nocssinput", true);
        colorPicker.focus();
        colorPicker.sendKeys("blue");
        colorPicker.sendKeys(Keys.TAB);
        Assertions.assertEquals("1", events.getText(),
                "New input in when text input is disabled should not trigger event");
    }

    @BrowserTest
    public void invalidCssInputIsDetected() {
        options.selectByText("Value");

        colorPicker.focus();
        colorPicker.sendKeys("weriuouwqero");
        colorPicker.sendKeys(Keys.TAB);

        NotificationElement notification = $(NotificationElement.class).last();
        Assertions.assertEquals("null", notification.getText(),
                "Invalid input was not detected");
        Assertions.assertEquals(null, colorPicker.getPropertyString("color"),
                "New value should be null");
        Assertions.assertTrue(colorPicker.getPropertyBoolean("invalid"),
                "Field should be invalid");
        options.deselectByText("Value");
        options.selectByText("Value");
        notification = $(NotificationElement.class).last();
        Assertions.assertEquals("#ffffff", notification.getText(),
                "Valid value was not detected");
        Assertions.assertFalse(colorPicker.getPropertyBoolean("invalid"),
                "Field should be valid");

        colorPicker.focus();
        colorPicker.sendKeys("weriuouwqero");
        colorPicker.sendKeys(Keys.TAB);
        notification = $(NotificationElement.class).last();
        Assertions.assertEquals("null", notification.getText(),
                "Invalid value was not detected");
        Assertions.assertEquals(null, colorPicker.getPropertyString("color"),
                "New value should be null");
        Assertions.assertTrue(colorPicker.getPropertyBoolean("invalid"),
                "Field should be invalid");

        colorPicker.focus();
        colorPicker.sendKeys("blue");
        colorPicker.sendKeys(Keys.TAB);
        notification = $(NotificationElement.class).last();
        Assertions.assertEquals("#0000ff", notification.getText(),
                "Valid value was not detected");
        Assertions.assertFalse(colorPicker.getPropertyBoolean("invalid"),
                "Field should be valid");
        Assertions.assertFalse(colorPicker.getPropertyBoolean("invalid"),
                "Field should be valid");
    }

    @BrowserTest
    public void helperTextWorks() {
        options.selectByText("Helper");
        String helperText = colorPicker.getHelperText();
        Assertions.assertEquals("Use this field to input a color.", helperText,
                "Helper text is not correct.");
    }

    @BrowserTest
    public void invalidAndErrorWorks() {
        options.selectByText("Invalid");
        options.selectByText("Error");
        String errorMessage = field.getPropertyString("errorMessage");
        Assertions.assertEquals("Error message.", errorMessage,
                "Error text is not correct.");
        Assertions.assertEquals(true,
                colorPicker.getComboBox().getPropertyBoolean("invalid"),
                "ComboBox is not invalid.");
        Assertions.assertEquals(true, field.getPropertyBoolean("invalid"),
                "CustomField is not invalid.");
    }

    @BrowserTest
    public void setValueFromServerWorks() {
        options.selectByText("Value");
        NotificationElement notification = $(NotificationElement.class).last();
        Assertions.assertEquals("#ffffff", notification.getText(),
                "Value change did not have right color");
        Assertions.assertEquals("#ffffff", colorPicker.getProperty("color"),
                "Color property was not set");
        Assertions.assertEquals("#ffffff",
                colorPicker.getPicker().getProperty("value"),
                "Color property was not propagated to input element");
        Assertions.assertEquals("#ffffff",
                colorPicker.getPicker().getPropertyString("value"),
                "Color value was not propagated to picker");
    }

    @BrowserTest
    public void setVariantsWorks() {
        variants.selectByText("COMPACT");
        Assertions.assertEquals("compact",
                colorPicker.getDomAttribute("theme"));
        ComboBoxElement combo = colorPicker.getComboBox();
        waitForElementInvisible(combo);
    }

    @BrowserTest
    public void colorPickerOpenScreenshotTest() throws IOException {
        colorPicker.openPopup();
        sleep();
        Assertions.assertTrue(testBench()
                .compareScreen(ImageFileUtil.getReferenceScreenshotFile(
                        "color-picker-popup-" + browser + ".png")));
    }

    @BrowserTest
    public void colorPickerWideScreenshotTest() throws IOException {
        options.selectByText("Wide");
        Assertions.assertTrue(colorPicker
                .compareScreen(ImageFileUtil.getReferenceScreenshotFile(
                        "color-picker-wide-" + browser + ".png")));
    }

    @BrowserTest
    public void colorPickerInvalidScreenshotTest() throws IOException {
        options.selectByText("Invalid");
        Assertions.assertTrue(colorPicker
                .compareScreen(ImageFileUtil.getReferenceScreenshotFile(
                        "color-picker-invalid-" + browser + ".png")));
    }

    @BrowserTest
    public void colorPickerReadOnlyScreenshotTest() throws IOException {
        options.selectByText("Read only");
        Assertions.assertTrue(colorPicker
                .compareScreen(ImageFileUtil.getReferenceScreenshotFile(
                        "color-picker-readonly-" + browser + ".png")));
        options.deselectByText("Read only");
        clear();
        Assertions.assertTrue(colorPicker
                .compareScreen(ImageFileUtil.getReferenceScreenshotFile(
                        "color-picker-" + browser + ".png")));
    }

    @BrowserTest
    public void colorPickerDisabledScreenshotTest() throws IOException {
        options.selectByText("Disabled");
        Assertions.assertTrue(colorPicker
                .compareScreen(ImageFileUtil.getReferenceScreenshotFile(
                        "color-picker-disabled-" + browser + ".png")));
        clear();
        Assertions.assertTrue(colorPicker
                .compareScreen(ImageFileUtil.getReferenceScreenshotFile(
                        "color-picker-" + browser + ".png")));
    }

    @BrowserTest
    public void colorPickerReadOnlyDisabledScreenshotTest() throws IOException {
        options.selectByText("Disabled");
        options.selectByText("Read only");
        Assertions.assertTrue(colorPicker
                .compareScreen(ImageFileUtil.getReferenceScreenshotFile(
                        "color-picker-readonly-disabled-" + browser + ".png")));
    }

    @BrowserTest
    public void colorPickerReadOnlyDisabledInvalidScreenshotTest()
            throws IOException {
        options.selectByText("Invalid");
        options.selectByText("Disabled");
        options.selectByText("Read only");
        Assertions.assertTrue(colorPicker
                .compareScreen(ImageFileUtil.getReferenceScreenshotFile(
                        "color-picker-readonly-disabled-invalid-" + browser
                                + ".png")));
    }

    @BrowserTest
    public void colorPickerThemableMixinScreenshotTest() throws IOException {
        clear();
        clear();
        Assertions.assertTrue(colorPicker
                .compareScreen(ImageFileUtil.getReferenceScreenshotFile(
                        "color-picker-border-" + browser + ".png")));
    }

    @BrowserTest
    public void colorPickerLabelWorks() {
        Assertions.assertEquals("Color", field.getLabel(),
                "Initial label was not propagated");
        field.setProperty("label", "Pick a color");
        Assertions.assertEquals("Pick a color", field.getLabel(),
                "Label update was not propagated");
    }

    @BrowserTest
    public void tooltipWorks() {
        Actions action = new Actions(getDriver());
        action.moveToElement(colorPicker).perform();
        TestBenchElement tooltip = colorPicker.$("vaadin-tooltip").first();
        waitUntil(driver -> tooltip.getDomAttribute("opened") != null);
        Assertions.assertNotNull(tooltip.getDomAttribute("opened"));
        Assertions.assertEquals("This is color picker", tooltip.getText(),
                "Correct tooltip was not found");
    }

    @BrowserTest
    public void tooltipNotShownWhenOpen() {
        colorPicker.openPopup();
        Actions action = new Actions(getDriver());
        action.moveToElement(colorPicker).perform();
        Assertions.assertThrows(NoSuchElementException.class,
                () -> $("vaadin-tooltip-overlay").single(),
                "Expected NoSuchElementException to be thrown");
    }

    @BrowserTest
    public void focusBlurEventWork() {
        clear();
        clear();
        colorPicker.getPicker().focus();
        NotificationElement notification = $(NotificationElement.class)
                .single();
        Assertions.assertEquals("Focused: true", notification.getText(),
                "Focus event not triggered on Picker");
        colorPicker.getComboBox().focus();
        notification = $(NotificationElement.class).get(1);
        Assertions.assertEquals("Blurred", notification.getText(),
                "Blur event not triggered on Picker");
        notification = $(NotificationElement.class).get(2);
        Assertions.assertEquals("Focused: true", notification.getText(),
                "Blur event not triggered on ComboBox");
        colorPicker.getComboBox().sendKeys(Keys.TAB);
        notification = $(NotificationElement.class).last();
        Assertions.assertEquals("Blurred", notification.getText(),
                "Blur event not triggered on ComboBox");
    }

    protected void waitForElementInvisible(final WebElement element) {
        waitUntil(ExpectedConditions.invisibilityOf(element));
    }

    private void clear() {
        $(ButtonElement.class).id("clear").click();
    }

    private void sleep() {
        if (!sleep) {
            return;
        }
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
        }
    }
}
