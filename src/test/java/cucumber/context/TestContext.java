package cucumber.context;

public class TestContext {

    private final PageObjectManager pageObjectManager;

    private String submitText;
    private String raceText;

    public TestContext() {
        pageObjectManager = new PageObjectManager();
    }

    public PageObjectManager getPageObjectManager() {
        return pageObjectManager;
    }

    public String getSubmitText() {
        return submitText;
    }

    public void setSubmitText(String submitText) {
        this.submitText = submitText;
    }

    public String getRaceText() {
        return raceText;
    }

    public void setRaceText(String raceText) {
        this.raceText = raceText;
    }
}