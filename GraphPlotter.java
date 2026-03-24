import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import static org.lwjgl.opengl.GL11.*;

import java.util.ArrayList;
import java.util.List;

public class GraphPlotter {

    private static List<float[]> parseInput(String input) {
        List<float[]> points = new ArrayList<>();
        String[] lines = input.split("\\n");
        for (String line : lines) {
        	//line = line.split("\\[STDOUT\\] ")[1];
            String[] parts = line.split(":");
            if (parts.length == 2) {
                try {
                    float x = Float.parseFloat(parts[0].trim());
                    float y = Float.parseFloat(parts[1].trim());
                    points.add(new float[]{x, -y});
                } catch (NumberFormatException e) {
                    System.err.println("Invalid number format in line: " + line);
                }
            }
        }
        System.out.println("Parsed Points:");
        for (float[] point : points) {
            System.out.println("x: " + point[0] + ", y: " + point[1]);
        }

        return points;
    }

    private static void initOpenGL() {
        GL.createCapabilities();
        glClearColor(1.0f, 1.0f, 1.0f, 1.0f); // White background
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();
        glOrtho(-180, 180, -180, 180, -1, 1); // Set orthographic view
        glMatrixMode(GL_MODELVIEW);
    }

    private static void drawGraph(List<float[]> points) {
        // Draw Axes
        glColor3f(0.0f, 0.0f, 0.0f); // Black color
        glBegin(GL_LINES);
        glVertex2f(-180, 0);
        glVertex2f(180, 0);
        glVertex2f(0, -180);
        glVertex2f(0, 180);
        glEnd();

        // Draw Points and Lines
        glColor3f(1.0f, 0.0f, 0.0f); // Red color
        glBegin(GL_LINE_STRIP);
        for (float[] point : points) {
            glVertex2f(point[0], point[1]);
        }
        glEnd();

        glPointSize(5.0f);
        glBegin(GL_POINTS);
        for (float[] point : points) {
            glVertex2f(point[0], point[1]);
        }
        glEnd();
    }

    public static void main(String[] args) {
        // Input string
        String input = """
        		50:50
        		0:0
        		
        		""";
        List<float[]> points = parseInput(input);

        if (!GLFW.glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }

        long window = GLFW.glfwCreateWindow(800, 800, "Graph Plotter", 0, 0);
        if (window == 0) {
            throw new RuntimeException("Failed to create GLFW window");
        }

        GLFW.glfwMakeContextCurrent(window);
        GLFW.glfwShowWindow(window);

        initOpenGL();

        while (!GLFW.glfwWindowShouldClose(window)) {
            glClear(GL_COLOR_BUFFER_BIT);

            drawGraph(points);

            GLFW.glfwSwapBuffers(window);
            GLFW.glfwPollEvents();
        }

        GLFW.glfwDestroyWindow(window);
        GLFW.glfwTerminate();
    }
}
