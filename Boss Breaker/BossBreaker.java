import javax.swing.JFrame;	//JFrame
import java.awt.*;			//Dimension, Canvas
import java.util.*;
import java.awt.event.*;
import java.awt.image.BufferStrategy;

import javax.imageio.*;
import java.io.*;

import java.applet.Applet;
import java.applet.AudioClip;

public class BossBreaker extends Canvas implements Runnable
{
	static final int WIDTH = 1500, HEIGHT = 940;
	static KeyInput skeleton = new KeyInput();
	static MouseInput mouse = new MouseInput();
	private Thread thread;

	private boolean running = false;

	static double time = 0;
	static double iframes = 0;
	static int health = 100;
	static int attempts = 0;
	static int current = 0;
	static double stun = 0;
	static int tutorial = 0;

	static boolean start = false;
	static boolean combat = false;
	static boolean lose = false;
	static boolean win = false;
	static Boss closest;

	//static Weapon triangle = new Weapon("Triangle",1,0,1,0,false,true);

	static ArrayList<Character> player = new ArrayList<Character>();
	static ArrayList<Boss> bosses= new ArrayList<Boss>();
	static ArrayList<Projectile> projectiles= new ArrayList<Projectile>();
	static ArrayList<Room> rooms = new ArrayList<Room>();

	static ArrayList<Image> imagelist= new ArrayList<Image>();
	static Image play;
	static Image oneclear;
	static Image oneunclear;
	static Image platform;
	static Image dummy;
	static Image brawlwin;

	//static ArrayList<Weapon> arsenal = new ArrayList<Weapon>();

	public BossBreaker()
	{
		new Window(WIDTH,HEIGHT,"BossBreaker",this);
		this.addKeyListener(skeleton);
		this.addMouseListener(mouse);
		requestFocus();
	}

	public synchronized void start()
	{
		try
		{
			play = ImageIO.read(getClass().getResource("player.png"));
			oneclear = ImageIO.read(getClass().getResource("r1clear.png"));
			oneunclear = ImageIO.read(getClass().getResource("r1unclear.png"));
			platform = ImageIO.read(getClass().getResource("platform.png"));
dummy = ImageIO.read(getClass().getResource("dummy.png"));
//bralwin = ImageIO.read(getClass().getResource("bralwin.png"));

			imagelist.add(dummy);
			imagelist.add(dummy);
		}
		catch(Exception e)
		{

		}
		thread = new Thread(this);
		thread.start();
		running = true;
	}

	public static void main(String args[]) throws IOException
	{
		Scanner s = new Scanner(new File("builder.txt"));

		Character valatrum = new Character();
		player.add(valatrum);
		bosses.add(new Boss(100, "Grade 9 Dummy"));
		bosses.get(0).addAttack(new Projectile(valatrum, 5, "Dsword", time+0.5, true));
		bosses.add(new Boss(200, "Bralwin"));
		bosses.get(1).addAttack(new Projectile(valatrum, 5, "Bsword", time+0.5, true));


		Room builder = new Room();
		while(s.hasNextLine())
		{
			String tempo = s.nextLine();
			String[] tem = tempo.split(",");
			if(tem[0].equals("add"))
			{
				if(tem[1].equals("1"))
				{
					builder.type = 1;
					rooms.add(builder);
					builder = new Room();
				}
				if(tem[1].equals("2"))
				{
					builder.type = 2;
					rooms.add(builder);
					builder = new Room();
				}
				if(tem[1].equals("3"))
				{
					builder.type = 3;
					rooms.add(builder);
					builder = new Room();
				}
			}
			else
			{
				if(tem[0].equals("platform"))
				{
					Platform temp = new Platform(Integer.parseInt(tem[1]),Integer.parseInt(tem[2]),Integer.parseInt(tem[3]),Integer.parseInt(tem[4]));
					builder.addPlatform(temp);
				}
			}
		}
		new BossBreaker();
	}

	public synchronized void stop()
	{
		try
		{
			thread.join();
			running=false;
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}

	public void run()
	{
		long lastTime = System.nanoTime();
		double amountOfTicks = 60.0;
		double ns = 1000000000 /amountOfTicks;
		double delta = 0;
		long timer = System.currentTimeMillis();
		int frames=0;
		while(running)
		{
			long now = System.nanoTime();
			delta += (now - lastTime) / ns;
			lastTime=now;
			while(delta>=1)
			{
				//tick
				delta--;
			}
			if(running)
				render();
			frames++;
			if(System.currentTimeMillis() - timer > 1000)
			{
				timer+=1000;
				System.out.println("FPS: "+frames);
				frames=0;
			}
		}
		stop();
	}

	public void render()
	{
		BufferStrategy bs = this.getBufferStrategy();
		if(bs == null)
		{
			this.createBufferStrategy(3);
			return;
		}
		Graphics g = bs.getDrawGraphics();

		skeleton.update();
		g.setColor(Color.BLACK);
		g.setFont(new Font("Monospaced",0,30));

		if(!start)
		{
			g.setColor(Color.BLACK);
			g.setFont(new Font("Monospaced",0,100));
			g.drawString("Boss Breaker",WIDTH/2-360,HEIGHT/4);
			g.setFont(new Font("Monospaced",0,30));
			g.drawString("Fight your way through my Gauntlet",WIDTH/2-360,HEIGHT/4+45);
			g.drawString("Defeat my champions to become the Boss Breaker!",WIDTH/2-342,HEIGHT/4+75);
			g.drawString("Press P to play",WIDTH/2-135,HEIGHT/2+90);
		}

		if(start)
		{
			//Add all the boss to bosses
			/*g.setColor(Color.BLACK);
			g.fillRect(0,0,WIDTH,HEIGHT);
			g.setColor(Color.WHITE);
			g.fillRect(100,100,WIDTH-200,HEIGHT-200);*/
			rooms.get(current).draw(g);
			player.get(0).draw(g);
			bosses.get(current).draw(g);
			g.setColor(Color.BLACK);

			if(tutorial <= 9)
			{
				if(tutorial == 0)
				{
					g.setColor(new Color(255,255,255,127));
					g.fillRect(WIDTH/4,HEIGHT/4,WIDTH/2,HEIGHT/3);
					g.setColor(Color.BLACK);
					g.drawString("Welcome to The Dungeon!",WIDTH/3,HEIGHT/3);
					g.drawString("Press A/D to move left and right!",WIDTH/3,HEIGHT/3+30);
				}
				if(tutorial == 1)
				{
					g.setColor(new Color(255,255,255,127));
					g.fillRect(WIDTH/4,HEIGHT/4,WIDTH/2,HEIGHT/3);
					g.setColor(Color.BLACK);
					g.drawString("Press Spacebar to jump!",WIDTH/3,HEIGHT/3);
					g.drawString("Fun fact, you have two jumps!",WIDTH/3,HEIGHT/3+30);
					g.drawString("",WIDTH/3,HEIGHT/3+30);
				}
				if(tutorial == 2)
				{
					g.setColor(new Color(255,255,255,127));
					g.fillRect(WIDTH/4,HEIGHT/4,WIDTH/2,HEIGHT/3);
					g.setColor(Color.BLACK);
					g.drawString("Press S to drop down through a platform!",WIDTH/3-100,HEIGHT/3);
					g.drawString("If you tap S too fast, you won't drop!",WIDTH/3-100,HEIGHT/3+30);
					g.drawString("(just in case you bump my broken S key!)",WIDTH/3-100,HEIGHT/3+60);
				}
				if(tutorial == 3)
				{
					g.setColor(new Color(255,255,255,127));
					g.fillRect(WIDTH/4,HEIGHT/4,WIDTH/2,HEIGHT/3);
					g.setColor(Color.BLACK);
					g.drawString("Press Q to dash!",WIDTH/3,HEIGHT/3);
					g.drawString("You're invincible while dashing!",WIDTH/3,HEIGHT/3+30);
				}
				if(tutorial == 4)
				{
					g.setColor(new Color(255,255,255,127));
					g.fillRect(WIDTH/4,HEIGHT/4,WIDTH/2,HEIGHT/3);
					g.setColor(Color.BLACK);
					g.drawString("Press F to parry!",WIDTH/3,HEIGHT/3);
					g.drawString("You're invincible while parrying!",WIDTH/3,HEIGHT/3+30);
				}
				if(tutorial == 5)
				{
					combat = true;
					g.setColor(new Color(255,255,255,127));
					g.fillRect(WIDTH/4,HEIGHT/4,WIDTH/2,HEIGHT/3);
					g.setColor(Color.BLACK);
					g.drawString("Left click to swing your sword!",WIDTH/3-25,HEIGHT/3);
					g.drawString("Cooldowns are shown in the top left!",WIDTH/3-25,HEIGHT/3+30);
				}
				if(tutorial == 6)
				{
					g.setColor(new Color(255,255,255,127));
					g.fillRect(WIDTH/4,HEIGHT/4,WIDTH/2,HEIGHT/3);
					g.setColor(Color.BLACK);
					g.drawString("Right click to shoot your bow!",WIDTH/3,HEIGHT/3);
					g.drawString("Cooldowns are shown in the top left!",WIDTH/3,HEIGHT/3+30);
				}
				if(tutorial == 7)
				{
					g.setColor(new Color(255,255,255,127));
					g.fillRect(WIDTH/4,HEIGHT/4,WIDTH/2,HEIGHT/3);
					g.setColor(Color.BLACK);
					g.drawString("Kill the dummy!",WIDTH/3,HEIGHT/3);
					g.drawString("Cooldowns are shown in the top left!",WIDTH/3,HEIGHT/3+30);
				}
				if(tutorial == 8)
				{
					g.setColor(new Color(255,255,255,127));
					g.fillRect(WIDTH/4,HEIGHT/4,WIDTH/2,HEIGHT/3);
					g.setColor(Color.BLACK);
					g.drawString("Tutorial complete!",WIDTH/3,HEIGHT/3);
					g.drawString("Defeat Bralwin the Barbarian!",WIDTH/3,HEIGHT/3+30);
				}
			}

			Room luigi = rooms.get(current);
			for(int a = 0; a < luigi.platforms.size(); a++)
			{
				Platform mario = ((Platform)(luigi.platforms.get(a)));
				Boss wario = bosses.get(current);
				if(player.get(0).collide(mario))
				{
					int cool = player.get(0).collide2(mario);
					if(cool == 1)
					{
						//System.out.println("Bottom");
					}
					if(cool == 2)
					{
						//System.out.println("Top");
						if(BossBreaker.skeleton.down)
						{
							if(BossBreaker.tutorial == 2)
							{
								BossBreaker.tutorial++;
							}
							continue;
						}
						else
						{
							if(player.get(0).dy > -1)
							{
								player.get(0).jumps = 2;
								player.get(0).y = mario.y-player.get(0).h;
								BossBreaker.bosses.get(BossBreaker.current).checky();
							}
						}
					}

					if(cool == 3)
					{
						//System.out.println("Right");
					}
					if(cool == 4)
					{
						//System.out.println("Left");
					}
				}

				if(wario.collide(mario))
				{
					int cool = wario.collide2(mario);
					if(cool == 1)
					{
						//System.out.println("Bottom");
					}
					if(cool == 2)
					{
						//System.out.println("Top");
						if(wario.passer)
						{
							continue;
						}
						else
						{
							if(wario.dy > -1)
							{
								wario.y = mario.y-wario.h;
							}
						}
					}
					if(cool == 3)
					{
						//System.out.println("Right");
					}
					if(cool == 4)
					{
						//System.out.println("Left");
					}
				}

			}
		}




		if(combat)
		{
			MouseEvent e = mouse.get();
			BossBreaker.bosses.get(BossBreaker.current).checkx();
			if(player.get(0).cdproj-time >= 0)
			{
				g.setColor(Color.WHITE);
				g.fillRect(0,0,100,100);
				g.setColor(Color.BLACK);
				g.drawString("Sword",0,30);
				g.drawString("Cooldown",0,60);
				g.drawString(player.get(0).cdproj-time+"",0,90);
			}
			if(e != null && e.getButton() == 1)
			{
				if(stun==0 && player.get(0).cdmelee == 0)
				{
					if(BossBreaker.tutorial == 5)
					{
						BossBreaker.tutorial++;
					}

					int mod = 0;
					if(player.get(0).right){mod=1;}else{mod=-1;}
					Projectile sword = new Projectile(bosses.get(current), 20, "sword", time+0.5, true);
					projectiles.add(sword);
					Sound.SLASH.play();
					player.get(0).cdmelee = BossBreaker.time+5;
				}
			}

			else if (e != null && e.getButton() == 3)
			{
				if(stun==0 && player.get(0).cdproj == 0)
				{
					if(BossBreaker.tutorial == 6)
					{
						BossBreaker.tutorial++;
					}

					projectiles.add(new Projectile(bosses.get(current), 10, "arrow", time+1000, false));
					player.get(0).cdproj = BossBreaker.time+3;
				}

			}

			if(health <= 0)
			{
				//Sound.DEFEAT.play();
				lose = true;
				combat = false;
				bosses.get(current).reset();
				player.get(0).reset();

				return;
			}

			//Bullet collisions
			for(int a = 0; a < projectiles.size(); a++)
			{
				if(projectiles.get(a) == null)
				{
					break;
				}
				if(projectiles.get(a).cooldown < time)
				{
					projectiles.remove(a);
					a--;
					continue;
				}

				projectiles.get(a).draw(g);

				//Bullet hits
				if(projectiles.get(a).collide(projectiles.get(a).target) && projectiles.get(a).cooldown > time)
				{
					if(projectiles.get(a).name.equals("sword") || projectiles.get(a).name.equals("arrow"))
					{
						((Boss)projectiles.get(a).target).health-=projectiles.get(a).damage;
					}
					else
					{
						BossBreaker.health-=projectiles.get(a).damage;
					}

					Sound.HIT.play();
					if(current != 0 && projectiles.get(a).right)
					{
						if(projectiles.get(a).name.equals("sword"))
						{
							projectiles.get(a).target.x+=100;
						}
						else
						{
							projectiles.get(a).target.x+=50;
						}
					}
					else
					{
						if(current != 0)
						{
							if(projectiles.get(a).name.equals("sword"))
							{
								projectiles.get(a).target.x-=100;
							}
							else
							{
								projectiles.get(a).target.x-=50;
							}
						}
					}

					projectiles.remove(a);
					a--;
				}
			}

			//Contact Damage
			for(int a = 0; a < bosses.size(); a++)
			{
				if(bosses.get(a).collide(player.get(0)) && iframes < time && !rooms.get(current).cleared)
				{
					if(player.get(0) instanceof Character)
					{
						if(player.get(0).parry)
						{
							player.get(0).parry = false;
							continue;
						}
						else
						{
							//System.out.println("Collision, "+player.get(0).x+", "+bosses.get(a).x);
							/*health-=10;
							//stun = 20;
							iframes = time+2;*/

						}
					}
				}
			}

			//Enemy defeat
			if(bosses.get(current).health <= 0 && bosses.get(current).phase <= 0 && !rooms.get(current).cleared)
			{
				rooms.get(current).cleared = true;
				if(current < bosses.size()-1)
				{
					Sound.SURVIVED.play();
				}
			}
			if(current >= bosses.size()-1 && rooms.get(current).cleared)
			{
				win = true;
				combat = false;
				Sound.VICTORY.play();
			}
		}

		if(lose)
		{
			g.setColor(Color.DARK_GRAY);
			g.fillRect(0,0,WIDTH,HEIGHT);
			g.setFont(new Font("Monospaced",0,30));
			g.setColor(Color.WHITE);
			g.drawString("You've been defeated by " + bosses.get(current).name + "!",BossBreaker.WIDTH/2-(bosses.get(current).name.length()*9)-216,HEIGHT/2-30);
			g.drawString("You beat " + current + " bosses.",WIDTH/2-162,HEIGHT/2);
			g.drawString("Press P to sharpen your weapons and try again.",WIDTH/2-414,HEIGHT/2+90);
			g.drawString("Press X to give up your dream of being the Boss Breaker.",WIDTH/2-504,HEIGHT/2+120);
		}

		if(win)
		{
			g.setColor(Color.DARK_GRAY);
			g.fillRect(0,0,WIDTH,HEIGHT);
			g.setFont(new Font("Monospaced",0,30));
			g.setColor(Color.WHITE);
			g.drawString("You've won the Gauntlet!",WIDTH/2-315,HEIGHT/2-30);
			g.drawString("Press X to retire in peace as the Boss Breaker.",WIDTH/2-423,HEIGHT/2+90);
		}

		//Timer based activities
		if(System.currentTimeMillis()%60 <= 5)
		{
			time++;
		}
		if(time > iframes)
		{
			iframes=0;
		}

		g.dispose();
		bs.show();
		//try{Thread.sleep(1);}catch(Exception e){}
	}
}

class Window extends Canvas
{
	public Window(int w, int h, String s, BossBreaker game)
	{
		JFrame frame = new JFrame(s);
		frame.setPreferredSize(new Dimension(w,h));
		frame.setMinimumSize(new Dimension(w,h));
		frame.setMaximumSize(new Dimension(w,h));
		frame.setResizable(true);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.add(game);
		frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
		frame.setUndecorated(true);
		frame.setVisible(true);
		game.start();
	}
}

class Thing
{
	int x,y,w,h,r,g,b;
	double dx,dy;
	Color color;

	public Thing()
	{
		r = 255;
		g = 0;
		b = 0;
		color = new Color(r,g,b);
	}
	public Thing(int px, int py, int pw, int ph)
	{
		x = px;
		y = py;
		w = pw;
		h = ph;
	}

	public boolean collide(Thing other)
	{
		if(this.x+this.w>other.x && this.y+this.h>other.y && this.x<other.x+other.w && this.y<other.y+other.h)
		{
			return true;
		}
		return false;
	}

	public int collide2(Thing other)
	{
		if(other.collision(x+w/3, y+h) || other.collision(x+w-w/3, y+h))
		{
			return 2;
			//Top of character
		}
		if(other.collision(x+w, y+h/3) || other.collision(x+w, y+h-h/3))
		{
			return 4;
			//Left side
		}
		if(other.collision(x, y+h/3) || other.collision(x, y+h-h/3))
		{
			return 3;
			//Right side of character
		}
		if(other.collision(x+w/3, y) || other.collision(x+w-w/3, y))
		{
			return 1;
			//Bottom of character
		}

		return 0;
		//other checks v2 tops, sides, and bottom and does stuff based on it
		//other engulfs this's points
	}

	public boolean collision(int Ox, int Oy)
	{
		//player calls v2
		if(this.x+this.w > Ox && this.y+this.h > Oy && this.x < Ox && this.y < Oy)
		{
			return true;
		}
		return false;
	}

	public void draw(Graphics g)
	{
		g.fillRect(x,y,w,h);
	}

	public void reset()
	{

	}
}

class Character extends Thing
{
	boolean dash, idash, parry, melee;
	boolean right;
	double slots;
	double speed;
	int jumps;
	double cdparry,cdproj, cddash, cdmelee;

	public Character()
	{
		super();
		slots = 0;
		w=108;
		h=186;
		y = BossBreaker.HEIGHT/2-h/2;
		x = BossBreaker.WIDTH/2-w/2;
		speed = 5;
		jumps = 2;
		dash = false;
		right = true; //false is left
		cdparry=cdproj = cdmelee = 0;
	}

	public void reset()
	{
		y = 100;
		x=125;
		dy = 0;
		dx = 0;
		dash = false;
		parry = false;
	}

	public void draw(Graphics g)
	{
		if(parry)
		{
			g.setColor(Color.GREEN);
		}
		else
		{
			g.setColor(Color.BLUE);
		}

		//g.fillRect(x,y,w,h);
		if (!right)
		{
			g.drawImage(BossBreaker.play,x+152,y-6,(200*-1),200,null);
		}
		else
		{
			g.drawImage(BossBreaker.play,x-46,y-6,(200*1),200,null);
		}
		g.drawString(BossBreaker.health + " / " + 100, x, y-20);
		if(BossBreaker.stun != 0)
		{
			if(BossBreaker.stun != 0)
			{
				if((BossBreaker.stun--/10) > 3)
				{
				return;
				}
			}
		}

		if(parry)
		{
			if(BossBreaker.time > BossBreaker.iframes)
			{
				parry = false;
			}
			return;
		}

		if(dash)
		{
			if(!right)
			{
				if(idash)
				{
					dx = -30;
					idash = false;
				}
				dx++;
			}
			else
			{
				if(idash)
				{
					dx=30;
					idash = false;
				}
				dx--;

			}
			dash = false;
			return;
		}

		if(BossBreaker.skeleton.right)
		{
			if(BossBreaker.tutorial == 0)
			{
				BossBreaker.tutorial++;
			}
			if(dx < 10)
			{
				dx++;
			}
			right  = true;
		}

		if(BossBreaker.skeleton.left)
		{
			if(BossBreaker.tutorial == 0)
			{
				BossBreaker.tutorial++;
			}
			if(dx > -10)
			{
				dx--;
			}
			right = false;
		}

		if(!BossBreaker.skeleton.left && !BossBreaker.skeleton.right)
		{
			if(dx>0)
			{
				dx--;
			}
			if(dx<0)
			{
				dx++;
			}
		}

		if(dy < 10)
		{
			dy+=2;
		}
		if(dy > 10)
		{
			dy-=2;
		}
		if(cdparry < BossBreaker.time)
		{
			cdparry=0;
		}
		if(cddash < BossBreaker.time)
		{
			cddash=0;
		}
		if(cdproj < BossBreaker.time)
		{
			cdproj=0;
		}
		if(cdmelee < BossBreaker.time)
		{
			cdmelee=0;
		}
		move();
	}

	public void move()
	{
		x = (int)(x+dx);
		y = (int)(y+dy);

		if(x <= 100)
		{
			if(BossBreaker.current > 0 && BossBreaker.rooms.get(BossBreaker.current).cleared)
			{
				BossBreaker.current--;
				x=BossBreaker.WIDTH-w-125;
			}
			else
			{
				x = 100;
			}
		}
		if(x >= BossBreaker.WIDTH-w-100)
		{
			if(BossBreaker.current < BossBreaker.rooms.size()-1 && BossBreaker.rooms.get(BossBreaker.current).cleared)
			{
				BossBreaker.current++;
				x=125;
			}
			else
			{
				x = BossBreaker.WIDTH-w-100;
			}
		}
		if(y <= 100)
		{
			y = 100;
			dy = 0;
		}
		if(y >= BossBreaker.HEIGHT-h-100)
		{
			y = BossBreaker.HEIGHT-h-100;
			jumps = 2;
			BossBreaker.bosses.get(BossBreaker.current).checky();
		}
	}
}

class Platform extends Thing
{
	public Platform(int ex, int why, int wid, int hei)
	{
		super();
		x = ex;
		y = why;
		w = wid;
		h = hei;
	}

	public void draw(Graphics g)
	{
		g.drawImage(BossBreaker.platform,x,y,w,h,null);
		//g.drawImage(BossBreaker.plat,x,y,w,h,null);
	}
}

class Boss extends Thing
{
	int maxh;
	int health;
	int speed;
	int phase;
	boolean jump;
	boolean passer;
	String name;
	ArrayList<Projectile> attacks;
	double cdattack;

	public Boss(int he, String s)
	{
		super();
		x=BossBreaker.WIDTH-(w*2);
		y=BossBreaker.HEIGHT-350;
		health = he;
		maxh = he;
		w=150;
		h=250;
		speed = 6;
		name = s;
		passer = false;
		attacks = new ArrayList<Projectile>();
		cdattack = 0;

		reset();
	}

	public void reset()
	{
		health = maxh;
		x=BossBreaker.WIDTH-(w*2);
		y=BossBreaker.HEIGHT-350;
	}

	public void draw(Graphics g)
	{
		//Health Bar
		g.setColor(Color.BLACK);
		g.fillRect(100,BossBreaker.HEIGHT-80, BossBreaker.WIDTH-200, 50);
		g.setColor(Color.RED);
		int wide = (BossBreaker.WIDTH-220)*health/maxh;
		g.fillRect(110,BossBreaker.HEIGHT-70,wide,30);
		g.setColor(Color.WHITE);
		g.drawString(name, BossBreaker.WIDTH/2-(name.length()*9), BossBreaker.HEIGHT-48);
		g.setColor(Color.BLACK);

		if(BossBreaker.tutorial < 7)
		{
			health = maxh;
		}
		if(health <= 0 && BossBreaker.tutorial == 7)
		{
			BossBreaker.tutorial++;
		}
		if(health <= 0)
		{
			return;
		}
		g.setColor(Color.RED);
		g.fillRect(x,y,w,h);
		g.drawImage(BossBreaker.imagelist.get(BossBreaker.current),x,y-(300-h),150,300,null);

		if(cdattack < BossBreaker.time)
		{
			cdattack = 0;
		}
		move();
	}

	public void move()
	{
		if(health <= 0 || BossBreaker.current == 0)
		{
			return;
		}

		x = (int)(x+dx);
		y = (int)(y+dy);

		if(dx>0)
		{
			dx--;
		}
		if(dx<0)
		{
			dx++;
		}
		if(dy < 10)
		{
			dy+=1;
		}
		if(dy > 10)
		{
			dy-=1;
		}

		if(x <= 100)
		{
			x = 100;
		}
		if(x >= BossBreaker.WIDTH-w-100)
		{
			x = BossBreaker.WIDTH-w-100;
		}
		if(y <= 100)
		{
			y = 100;
			dy = 0;
		}
		if(y >= BossBreaker.HEIGHT-h-100)
		{
			y = BossBreaker.HEIGHT-h-100;
		}
	}

	int diffx()
	{
		Character valatrum = BossBreaker.player.get(0);
		int diff = (valatrum.x + valatrum.w/2) - (this.x + this.w/2);
		return diff;
	}

	int diffy()
	{
		Character valatrum = BossBreaker.player.get(0);
		int diff = (valatrum.y + valatrum.h/2) - (this.y + this.h/2);
		return diff;
	}

	void checkx()
	{
		int random = ((int)(Math.random()*attacks.size()));
		Projectile temp = new Projectile(attacks.get(random).target, attacks.get(random).damage, attacks.get(random).name, BossBreaker.time+5, attacks.get(random).melee);
			if(temp.melee)
		{
			if(diffx() <= 100 && diffx() >= -100)
			{
			 	if(cdattack == 0)
				{
					BossBreaker.projectiles.add(temp);
					random = ((int)(Math.random()*attacks.size()));
					cdattack=BossBreaker.time+10;
				}
			}
			if(diffx() < 0)
			{
				dx = speed*-1;
			}
			if(diffx()+temp.w/2 > 0)
			{
				dx = speed;
			}

		}


	}

	void checky()
	{
		if(diffy() < h/2*-1 && diffy() > -500)
		{
			if(y <= 100)
			{
				dy = 20;
				return;
			}
			dy = -20;
		}
		if(diffy() > 500)
		{
			passer = true;
		}
	}

	void addAttack(Projectile p)
	{
		attacks.add(p);
	}
}


class Projectile extends Thing
{
	int damage;
	Thing target;
	Image attack;
	boolean right;
	double cooldown;
	String name;
	boolean melee;

	public Projectile(Thing t, int d, String s, double c, boolean b)
	{
		super();
		damage = d;
		target = t;
		int mod = 0;
		cooldown = c;
		name = s;
		melee = b;
		if(name.equals("sword") || name.equals("arrow"))
		{
			if(BossBreaker.player.get(0).right){mod=1;}else{mod=-1;}
			x=BossBreaker.player.get(0).x + 30*(mod);
			if(mod==1)
			{
				x+=60;
			}
			else
			{
				x-=60;
			}
		}
		if(!(s.equals("sword") || s.equals("arrow")))
		{
			x = BossBreaker.bosses.get(BossBreaker.current).x;
		}

		if(s.equals("sword") || s.equals("arrow"))
		{
			y=BossBreaker.player.get(0).y+50;
		}
		else
		{
			y=BossBreaker.bosses.get(BossBreaker.current).y+70;
		}


		try
		{
			attack = ImageIO.read(getClass().getResource(s+ ".png"));
		}
		catch(Exception e)
		{

		}
		right = BossBreaker.player.get(0).right;
		if(name.equals("sword"))
		{
			super.w=120;
			super.h=30;
		}
		else
		{
			super.w=10;
			super.h=10;
		}
	}

	void move()
	{
		if(name.equals("sword"))
		{
			int mod = 0;
			if(BossBreaker.player.get(0).right){mod=1;}else{mod=-1;}
			x=BossBreaker.player.get(0).x + 30*(mod);
			if(mod==1)
			{
				x+=60;
				right = true;
			}
			else
			{
				x-=60;
				right = false;
			}

			y=BossBreaker.player.get(0).y+50;
			return;
		}
		if(right)
		{
			x+=10;
		}
		else
		{
			x-=10;
		}
	}

	public void draw(Graphics g)
	{
		if(cooldown < BossBreaker.time)
		{
			return;
		}
		g.setColor(Color.GREEN);
		g.fillRect(x,y,w,h);
		move();
	}
}



class KeyInput implements KeyListener
{
	private boolean[] keys = new boolean[1200];
	public boolean up,down,left,right,space,q,p,m,n,x,l,f,i,e,g,k,j,r;

	public void update()
	{
		up = keys[KeyEvent.VK_W];
		down = keys[KeyEvent.VK_S];
		left = keys[KeyEvent.VK_A];
		right = keys[KeyEvent.VK_D];
		space = keys[KeyEvent.VK_SPACE];

		q = keys[KeyEvent.VK_Q];
		p = keys[KeyEvent.VK_P];
		x = keys[KeyEvent.VK_X];
		e = keys[KeyEvent.VK_E];
		f = keys[KeyEvent.VK_F];
		r = keys[KeyEvent.VK_R];
	}

	public void keyPressed(KeyEvent event)
	{
		keys[event.getKeyCode()] = true;
		update();
		if(x)
		{
			System.exit(0);
		}

		if(p)
		{
			if(BossBreaker.lose)
			{
				BossBreaker.start = true;
				BossBreaker.lose = false;
				BossBreaker.combat = true;
				BossBreaker.attempts++;
				BossBreaker.time = 0;
				BossBreaker.iframes = 0;
				BossBreaker.health = 100;
				BossBreaker.player.get(0).cdproj = 0;
			}
			if(!BossBreaker.start)
			{
				BossBreaker.start = true;
				BossBreaker.attempts++;
			}
		}

		if(BossBreaker.start)
		{
			/*if(n)
			{
				if(!BossBreaker.shopping && !BossBreaker.inventory)
				{

				}
			}*/
		}
	}
	public void keyReleased(KeyEvent e)
	{
		if(BossBreaker.skeleton.space && BossBreaker.player.get(0).jumps > 0 || BossBreaker.skeleton.up && BossBreaker.player.get(0).jumps > 0)
		{
			if(BossBreaker.tutorial == 1)
			{
				BossBreaker.tutorial++;
			}
			BossBreaker.player.get(0).dy=-27;
			BossBreaker.player.get(0).jumps--;
			//fix Sound.JUMP.play();
		}

		if(BossBreaker.skeleton.q)
		{
			if(BossBreaker.tutorial == 3)
			{
				BossBreaker.tutorial++;
			}
			if(BossBreaker.player.get(0).cddash == 0)
			{
				BossBreaker.player.get(0).dash = true;
				BossBreaker.player.get(0).idash = true;
				BossBreaker.iframes = BossBreaker.time+3;
				BossBreaker.player.get(0).cddash = BossBreaker.time+3;

			}
		}

		if(BossBreaker.skeleton.f)
		{
			if(BossBreaker.tutorial == 4)
			{
				BossBreaker.tutorial++;
			}
			if(BossBreaker.player.get(0).cdparry == 0)
			{
				BossBreaker.player.get(0).parry = true;
				BossBreaker.iframes = BossBreaker.time+1;
				BossBreaker.player.get(0).cdparry = BossBreaker.time+3;
			}
		}

		keys[e.getKeyCode()] = false;
	}
	public void keyTyped(KeyEvent e)
	{
	}
}

class MouseInput extends MouseAdapter
{
	public MouseEvent event;
	public int x, y;

	public MouseInput()
	{
		super();
		event = null;
		x=y=0;
	}

	public void mousePressed(MouseEvent e)
	{
		//event = e;
		/*x=e.getX();
		y=e.getY();*/
	}

	public void mouseReleased(MouseEvent e)
	{

	}
	public void mouseClicked(MouseEvent e)
	{
		event = e;
	}
	public MouseEvent get()
	{
		MouseEvent t = event;
		event = null;
		return t;
	}
}

class Sound
{
	public static final AudioClip VICTORY = Applet.newAudioClip(Sound.class.getResource("victory.wav"));
	public static final AudioClip SURVIVED= Applet.newAudioClip(Sound.class.getResource("survived.wav"));
	public static final AudioClip SLASH= Applet.newAudioClip(Sound.class.getResource("slash.wav"));
	public static final AudioClip HIT = Applet.newAudioClip(Sound.class.getResource("lunge.wav"));
}

class Room<E extends Comparable <E>>
{
	Boss boss;
	ArrayList<Platform> platforms = new ArrayList<Platform>();
	boolean cleared;
	int type;

	public Room()
	{
	}

	public Room(Boss b, int a)
	{
		boss = b;
		type = a;
	}

	void draw(Graphics g)
	{
		if(type == 1 && !cleared)
		{
			g.drawImage(BossBreaker.oneunclear,0,0,BossBreaker.WIDTH,BossBreaker.HEIGHT,null);
		}
		if(type == 1 && cleared)
		{
			g.drawImage(BossBreaker.oneclear,0,0,BossBreaker.WIDTH,BossBreaker.HEIGHT,null);
		}

		/*if(type == 2 && !cleared)
		{
			g.drawImage(BossBreaker.twouncleared,0,0,BossBreaker.WIDTH,BossBreaker.HEIGHT,null);
		}
		if(type == 2 && cleared)
		{
			g.drawImage(BossBreaker.twoclear,0,0,BossBreaker.WIDTH,BossBreaker.HEIGHT,null);
		}

		if(type == 3 && !cleared)
		{
			g.drawImage(BossBreaker.threeuncleared,0,0,BossBreaker.WIDTH,BossBreaker.HEIGHT,null);
		}
		if(type == 3 && cleared)
		{
			g.drawImage(BossBreaker.threeclear,0,0,BossBreaker.WIDTH,BossBreaker.HEIGHT,null);
		}*/

		for(int a = 0; a < platforms.size(); a++)
		{
			platforms.get(a).draw(g);
		}
	}

	void addPlatform(Platform p)
	{
		platforms.add(p);
	}

	void addBoss(Boss b)
	{
		boss = b;
	}
}
