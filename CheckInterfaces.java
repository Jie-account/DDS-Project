import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

public class CheckInterfaces {
    public static void main(String[] args) {
        try {
            System.out.println("=== Check ZRDDS interfaces and classes ===");

            // Check DataReaderListener
            try {
                Class<?> listenerClass = Class.forName("com.zrdds.infrastructure.DataReaderListener");
                System.out.println("DataReaderListener class found");

                Method[] methods = listenerClass.getMethods();
                System.out.println("DataReaderListener methods:");
                for (Method method : methods) {
                    System.out.println("- " + method.getName());
                }
            } catch (ClassNotFoundException e) {
                System.out.println("DataReaderListener class not found");
            }

            // Check BytesTypeSupport
            try {
                Class<?> typeSupportClass = Class.forName("com.zrdds.infrastructure.BytesTypeSupport");
                System.out.println("\nBytesTypeSupport class found");

                Method[] methods = typeSupportClass.getMethods();
                System.out.println("BytesTypeSupport methods:");
                for (Method method : methods) {
                    System.out.println("- " + method.getName());
                }
            } catch (ClassNotFoundException e) {
                System.out.println("BytesTypeSupport class not found");
            }

            // Check if there are any data reading methods
            System.out.println("\n=== Looking for data reading methods ===");
            try {
                Class<?> ddsifClass = Class.forName("com.zrdds.simpleinterface.DDSIF");
                Method[] methods = ddsifClass.getMethods();

                for (Method method : methods) {
                    if (method.getName().toLowerCase().contains("read") ||
                            method.getName().toLowerCase().contains("receive") ||
                            method.getName().toLowerCase().contains("get")) {
                        System.out.println("Potential data reading method: " + method.getName());
                        Parameter[] params = method.getParameters();
                        for (Parameter param : params) {
                            System.out.println("  - " + param.getType().getSimpleName());
                        }
                    }
                }
            } catch (ClassNotFoundException e) {
                System.out.println("DDSIF class not found");
            }

        } catch (Exception e) {
            System.err.println("Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
