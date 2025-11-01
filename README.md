# CAM Helper

**This is a path visualizer for contour logic in CAM software.**

![til](./ezgif-3ece2528820140.gif)

I am a member of a robotics team. Recently, I encountered an issue while working with some commercialized cam software. The software doesn't understand the inner and outer contours; of course, this is due to the "winding number problem" that causes modern computers to not understand what the inside and outside of a shape are.

Well, what do we get with this? In many cases of Computer Aided Design, it deals with complicated shapes that self-intersect or have holes. And due to this problem, many CAM software use different methods to take out the calculations and just use set protocols to define the in and out of a line. Say Ucancam here, they used the characteristic of a line, as long as it has a head and a tail point it's left is inner and its right is outer.

![_alt text](images/inner.jpg)

I developed this tool for our fabrication team to use. And also, if anyone is using Ucancam. I will contine to expand this project to help with other CAM software logic so this is a long term project

# How to use

1. Apply the path in your own CAM software in any orientation of the sketch that you want to cut
2. Then, you can input an image or freehand the sketch
3. Switch the orientation within the tool according to your CAM software
4. Then, input the path in the CAM software according to the optimal order you want to cut.

![_alt text](images/sample.jpg)

##  Setup

### Prerequisites
Before running the application, make sure you have the following installed:
- **Java Development Kit (JDK) 17 or later**  
  
---

###  Running 

#### Option 1: Run from JAR file
If you just want to use the app:

1. Make sure Java is installed by running:
   ```bash
   java -version
2.  Navigate to the folder containing the .jar file.

3. Run the app using:
   ```bash
   java -jar out/artifacts/CAM_Helper_jar/CAM_Helper.jar  
#### **Option 2: Run from source code**
If you want to modify or build the app yourself:

1.  Clone or download the repository
