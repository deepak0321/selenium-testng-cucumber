package pages;

import org.openqa.selenium.By;

public class TabsWindowsPage extends BasePage{


    private static final By heading = By.xpath("//h1[text()='How to Handle Tabs and Windows in Selenium and Playwright']");
    private static final By openLinkInNewTab = By.cssSelector("#tw-open-new-tab");
    private static final By newTabSuccessText = By.cssSelector("[data-testid='result-s01']");
    private static final By openTabAButton = By.cssSelector("#tw-tab-a");

    public void openNewTabA(){
        click(openTabAButton);
        switchToWindow(driver -> driver.getTitle().contains("QA Playground — Practice Selenium, Playwright & Cypress"));
    }
    @Override
    public boolean isPageLoaded() {
        return isVisible(heading);
    }
}
