import java.awt.image.BufferedImage;
import java.util.EmptyStackException;

public class BufferedImageStack {

    private BufferedImage[] s;
    private int c; // Capacity
    private int top;

    public BufferedImageStack() 
	{
        c = 2;
        // This now correctly initializes the INSTANCE variable 's'
        s = new BufferedImage[c];
        top = -1;
    }

    public void push(BufferedImage someBufferedImage) 
	{
        // Check if the array is full and needs to be resized
        if (top == c - 1) 
		{
            BufferedImage[] newStackArray = new BufferedImage[c * 2];
            System.arraycopy(s, 0, newStackArray, 0, c);
            s = newStackArray;
            c *= 2;
        }
        // Increment top and add the element
        s[++top] = someBufferedImage;
    }

    public BufferedImage pop() 
	{
        if (isEmpty()) {
            throw new EmptyStackException();
        }
        // Get the top element, set its place in the array to null, and decrement top
        BufferedImage poppedImage = s[top];
        s[top] = null;
        top--;
        return poppedImage;
    }
    
    public BufferedImage peek() 
	{
        if (isEmpty()) {
            throw new EmptyStackException();
        }
        // Return the top element without removing it
        return s[top];
    }

    public boolean isEmpty() 
	{
        // A stack is empty if top is -1
        return (top == -1);
    }

    public BufferedImage get(int index) 
	{
        // Check against the number of items in the stack (top), not the array length
        if (index > top || index < 0) 
		{
            throw new IndexOutOfBoundsException("Index " + index + " is out of bounds for stack size " + getSize());
        }
        return s[index];
    }

    public int getSize() 
	{
        // The size is simply the top index + 1
        return top + 1;
    }

    public int getArraySize() 
	{
        return c; // Or s.length, which is the current capacity
    }
}