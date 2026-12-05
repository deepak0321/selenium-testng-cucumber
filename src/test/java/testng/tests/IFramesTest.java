package testng.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.IFramesPage;
import pages.PracticePage;
import testng.base.BaseTest;

public class IFramesTest extends BaseTest {

    @Test(description = "Nested Frames Test")
    public void nestedFrames(){
        HomePage homePage = new HomePage();
        Assert.assertTrue(homePage.isPageLoaded());
        IFramesPage iFramesPage = homePage.goToPracticePage().goToIFrames();
        Assert.assertTrue(iFramesPage.isPageLoaded());
        Assert.assertTrue(iFramesPage.enterNestedFrames());
        iFramesPage.switchToMainFrame();
    }
}
