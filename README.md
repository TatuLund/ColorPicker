[![Published on Vaadin  Directory](https://img.shields.io/badge/Vaadin%20Directory-published-00b4f0.svg)](https://vaadin.com/directory/component/colorpicker)
[![Stars on Vaadin Directory](https://img.shields.io/vaadin-directory/star/colorpicker.svg)](https://vaadin.com/directory/component/colorpicker)

# ColorPicker

ColorPicker component for Vaadin 23.1+.

## Features

The component has design that fits Vaadin family of components, aka Lumo desing system. 

* Graphical color picker
* Text input accepts any css compatible color or preset color
* Dropdown can be populated by color presets
* Small, compact, etc. theme variants
* Tooltip
* Supports HTML captions for presets

## Unit and integration tests

Primary motivation of this add-on is to demonstrate how to implement unit and integation
tests for Vaadin add-on or custom component. This add-on features full test suite

* Unit testing the server side Java code
* TestBench based integration tests of the web-component part
* Visual screen shot tests with TestBench verifying the styles

Read more about creating robust add-ons with unit and integration tests in my blog
post:

https://vaadin.com/blog/custom-component-unit-and-integration-testing-tips

Note: After writing the blog post the test kit has been refactored to run both on
Chrome and Firefox. 

## Development instructions

JavaScript and TypeScript modules can either be published as an NPM package or be kept as local
files in your project. The local modules should be put in
`src/main/resources/META-INF/frontend` so that they are automatically found and 
used in the using application.

This location is for bundled frontend sources. Reserve
`src/main/resources/META-INF/resources` for runtime static resources; the old
`META-INF/resources/frontend` bundle-source location is deprecated in Vaadin 25.

If the modules are published then the package should be noted in the component 
using the `@NpmPackage` annotation in addition to using `@JsModule` annotation.


Starting the test/demo server:
1. Run `mvn jetty:run`.
2. Open http://localhost:8080 in the browser.

To verify the disabled state in the demo, select **Disabled**, then click
**Clear** without unchecking **Disabled** first. Both the color input and the
preset dropdown should be usable again.

Running unit and integration tests
1. Run `mvn verify -Pit`.

## Publishing to Vaadin Directory

You can create the zip package needed for [Vaadin Directory](https://vaadin.com/directory/) using
```
mvn versions:set -DnewVersion=1.0.0 # You cannot publish snapshot versions 
mvn install -Pdirectory
```

The package is created as `target/colorpicker-1.0.0.zip`

For more information or to upload the package, visit https://vaadin.com/directory/my-components?uploadNewComponent
