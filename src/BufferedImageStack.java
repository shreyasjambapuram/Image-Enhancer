import java.awt.image.BufferedImage;
import java.util.*;


public class BufferedImageStack{
	
	private BufferedImage[] s;
	private int c;
	private int top;
	public BufferedImageStack()
	{
		c = 2;
		BufferedImage[] s = new BufferedImage[c];
		top = -1;
	}
	
	 public void push(BufferedImage someBufferedImage) 
	 {
	        if (top == c - 1) 
	        {
	            BufferedImage[] newStackArray = new BufferedImage[c * 2];
	            System.arraycopy(s, 0, newStackArray, 0, c);
	            s = newStackArray;
	            c *= 2;
	        }
	        s[++top] = someBufferedImage;
	 }
	 
	 public BufferedImage pop()
		{
			if(s.length == 0)
			{
				 throw new java.util.EmptyStackException();
			}
			else
			{
				BufferedImage set = s[s.length-1];
				s[s.length-1] = null;
				return set;
			}
		}
		
		public boolean isEmpty()
		{
			if(s.length == 0)
			{
				return true;
			}
			return false;
		}
		
		public BufferedImage get(int index)
		{
			if(index > s.length-1)
			{
				throw new IndexOutOfBoundsException ("index out of range.");
			}
			else
			{
				return(s[index]);
			}
		}
		
		public int getSize()
		{
			int count = 0;
			for(int x = 0; x < s.length;x++)
			{
				if(s[x]!=null)
				{
					count++;
				}
			}
			return count;
			
		}
	 
		public int getArraySize()
		{
			return s.length;
		}


	
}
	
