package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public class IFramesPage extends BasePage{

    private static final By heading = By.xpath("//h1[text()='How to Handle iFrames in Selenium and Playwright']");
    private static final By outerFrame = By.cssSelector("[data-testid='iframe-outer']");
    private static final By innerFrame = By.cssSelector("[name='inner-frame']");
    private static final By secretInput = By.id("inner-secret-input");
    private static final By unlockButton = By.cssSelector("#inner-submit-btn");
    private static final By successText = By.xpath("//p[contains(text(),'Unlocked with:')]");


    public boolean enterNestedFrames(){
        switchToFrame(outerFrame);
        switchToFrame(innerFrame);
        type(secretInput,"secret");
        click(unlockButton);
        return isVisible(successText);
    }

    public void switchToMainFrame(){
        switchToMainContent();
    }

    @Override
    public boolean isPageLoaded() {
        return isVisible(heading);
    }
}
