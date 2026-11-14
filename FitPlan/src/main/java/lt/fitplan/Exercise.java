
package lt.fitplan;

public class Exercise {

    private final String id;
    private final String name;
    private final String group;
    private final String variant;

    public Exercise(String id, String name, String group, String variant) {
        this.id = id;
        this.name = name;
        this.group = group;
        this.variant = variant;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getGroup() {
        return group;
    }

    public String getVariant() {
        return variant;
    }
}
