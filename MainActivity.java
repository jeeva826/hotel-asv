package com.hotelasv;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import android.text.InputType;
import java.util.*;
import java.text.SimpleDateFormat;

public class MainActivity extends Activity {
    private DB db;
    private LinearLayout root, content, nav;
    private final int green = Color.rgb(25, 115, 75);
    private final int pale = Color.rgb(235, 246, 239);
    private final Map<Integer,Integer> cart = new LinkedHashMap<>();
    private int selectedCustomer = -1;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DB(this);
        showShell("Dashboard");
    }
    private TextView text(String s, int size, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(Color.rgb(35,45,40)); t.setPadding(4,8,4,8);
        if(bold)t.setTypeface(null, Typeface.BOLD); return t;
    }
    private Button button(String s, Runnable r) {
        Button b = new Button(this); b.setText(s); b.setAllCaps(false);
        b.setTextColor(Color.WHITE); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));
        b.setOnClickListener(v -> r.run()); return b;
    }
    private LinearLayout column() { LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(16,8,16,12); return l; }
    private void showShell(String page) {
        root=column(); root.setBackgroundColor(Color.WHITE);
        TextView header=text("HOTEL ASV",22,true); header.setTextColor(Color.WHITE); header.setBackgroundColor(green); header.setPadding(18,18,12,18); root.addView(header);
        TextView sub=text(page,18,true); root.addView(sub);
        ScrollView sc=new ScrollView(this); content=column(); sc.addView(content); root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        nav=new LinearLayout(this); nav.setBackgroundColor(pale);
        String[] tabs={"Home","Customers","Food Menu","Billing","Orders"};
        for(String tab:tabs){ Button b=new Button(this); b.setText(tab); b.setTextSize(10); b.setAllCaps(false); b.setOnClickListener(v->open(tab)); nav.addView(b,new LinearLayout.LayoutParams(0,-2,1)); }
        root.addView(nav); setContentView(root);
        switch(page){case "Dashboard": dashboard();break;case "Customers": customers();break;case "Food Menu": foods();break;case "Billing": billing();break;case "Orders": orders();break;}
    }
    private void open(String s){showShell(s.equals("Home")?"Dashboard":s);}
    private void dashboard(){
        int today=db.todayOrders(); double sales=db.todaySales();
        content.addView(text("Welcome to Hotel ASV",20,true));
        content.addView(text("Today's sales: ₹ "+money(sales),18,true));
        content.addView(text("Orders today: "+today,16,false));
        content.addView(text("Customers: "+db.count("customers")+"    Food items: "+db.count("foods"),16,false));
        content.addView(button("Create New Bill",()->showShell("Billing")));
        content.addView(button("Add Food Item",()->addFood()));
        content.addView(text("Recent orders",18,true));
        for(String row:db.recentOrders()) content.addView(text(row,14,false));
        content.addView(text("All information is stored locally on this device.",12,false));
    }
    private void customers(){
        content.addView(button("+ Add Customer",()->addCustomer()));
        for(String[] c:db.customers()) content.addView(text(c[1]+"  •  "+c[2],16,true));
    }
    private void foods(){
        content.addView(button("+ Add Food Item",()->addFood()));
        for(String[] f:db.foods()) content.addView(text(f[1]+"  •  ₹ "+f[2],16,true));
    }
    private void billing(){
        content.addView(text("1. Select customer",17,true));
        Spinner sp=new Spinner(this); List<String> names=new ArrayList<>(); names.add("Walk-in customer");
        List<String[]> customers=db.customers(); for(String[] c:customers) names.add(c[1]+" ("+c[2]+")");
        sp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));
        content.addView(sp); sp.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(android.widget.AdapterView<?> a){}
            public void onItemSelected(android.widget.AdapterView<?> a,View v,int p,long id){selectedCustomer=p==0?-1:Integer.parseInt(customers.get(p-1)[0]);}
        });
        content.addView(button("+ Create New Customer",()->{addCustomer();}));
        content.addView(text("2. Add food items",17,true));
        for(String[] f:db.foods()){
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            TextView label=text(f[1]+"  ₹"+f[2],15,true); row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
            Button minus=new Button(this); minus.setText("−"); Button plus=new Button(this); plus.setText("+");
            int id=Integer.parseInt(f[0]); TextView qty=text("0",16,true);
            Runnable update=()->qty.setText(""+cart.getOrDefault(id,0));
            minus.setOnClickListener(v->{int n=Math.max(0,cart.getOrDefault(id,0)-1);if(n==0)cart.remove(id);else cart.put(id,n);update.run();});
            plus.setOnClickListener(v->{cart.put(id,cart.getOrDefault(id,0)+1);update.run();});
            row.addView(minus);row.addView(qty);row.addView(plus);content.addView(row);
        }
        content.addView(button("Save Bill",()->saveBill()));
    }
    private void saveBill(){
        if(cart.isEmpty()){toast("Please add at least one food item");return;}
        long order=db.saveOrder(selectedCustomer,cart);
        cart.clear(); toast("Bill saved. Order #"+order); showShell("Orders");
    }
    private void orders(){
        for(String s:db.recentOrders()) content.addView(text(s,15,true));
        if(db.recentOrders().isEmpty()) content.addView(text("No orders yet.",14,false));
    }
    private EditText field(String hint, boolean numeric){
        EditText e=new EditText(this);e.setHint(hint); if(numeric)e.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);return e;
    }
    private void addCustomer(){
        LinearLayout box=column(); EditText name=field("Customer name",false), phone=field("Phone number",true);
        box.addView(name);box.addView(phone);
        new AlertDialog.Builder(this).setTitle("New Customer").setView(box)
        .setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{
            if(name.getText().toString().trim().isEmpty()){toast("Enter customer name");return;}
            db.addCustomer(name.getText().toString().trim(),phone.getText().toString().trim());toast("Customer saved");showShell("Customers");
        }).show();
    }
    private void addFood(){
        LinearLayout box=column(); EditText name=field("Food item name",false), price=field("Price (₹)",true);
        box.addView(name);box.addView(price);
        new AlertDialog.Builder(this).setTitle("Add Food Item").setView(box)
        .setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{
            try{String n=name.getText().toString().trim();double p=Double.parseDouble(price.getText().toString());if(n.isEmpty()||p<0)throw new Exception();db.addFood(n,p);toast("Food item saved");showShell("Food Menu");}
            catch(Exception ex){toast("Enter a valid name and price");}
        }).show();
    }
    private String money(double n){return String.format(Locale.US,"%.2f",n);}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    @Override protected void onDestroy(){db.close();super.onDestroy();}

    private class DB extends android.database.sqlite.SQLiteOpenHelper {
        DB(android.content.Context c){super(c,"hotel_asv.db",null,1);}
        public void onCreate(android.database.sqlite.SQLiteDatabase d){
            d.execSQL("CREATE TABLE customers(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,phone TEXT)");
            d.execSQL("CREATE TABLE foods(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,price REAL NOT NULL)");
            d.execSQL("CREATE TABLE orders(id INTEGER PRIMARY KEY AUTOINCREMENT,customer_id INTEGER,total REAL,created_at TEXT)");
            d.execSQL("CREATE TABLE order_items(id INTEGER PRIMARY KEY AUTOINCREMENT,order_id INTEGER,food_id INTEGER,food_name TEXT,price REAL,qty INTEGER,line_total REAL)");
        }
        public void onUpgrade(android.database.sqlite.SQLiteDatabase d,int o,int n){}
        int count(String table){android.database.Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM "+table,null);c.moveToFirst();int n=c.getInt(0);c.close();return n;}
        void addCustomer(String n,String p){android.content.ContentValues v=new android.content.ContentValues();v.put("name",n);v.put("phone",p);getWritableDatabase().insert("customers",null,v);}
        void addFood(String n,double p){android.content.ContentValues v=new android.content.ContentValues();v.put("name",n);v.put("price",p);getWritableDatabase().insert("foods",null,v);}
        List<String[]> customers(){List<String[]> a=new ArrayList<>();android.database.Cursor c=getReadableDatabase().rawQuery("SELECT id,name,COALESCE(phone,'') FROM customers ORDER BY name",null);while(c.moveToNext())a.add(new String[]{c.getString(0),c.getString(1),c.getString(2)});c.close();return a;}
        List<String[]> foods(){List<String[]> a=new ArrayList<>();android.database.Cursor c=getReadableDatabase().rawQuery("SELECT id,name,price FROM foods ORDER BY name",null);while(c.moveToNext())a.add(new String[]{c.getString(0),c.getString(1),c.getString(2)});c.close();return a;}
        long saveOrder(int customer,Map<Integer,Integer> cart){
            android.database.sqlite.SQLiteDatabase d=getWritableDatabase();d.beginTransaction();
            try{
                double total=0;for(String[] f:foods()){int id=Integer.parseInt(f[0]);total+=Double.parseDouble(f[2])*cart.getOrDefault(id,0);}
                android.content.ContentValues ov=new android.content.ContentValues();if(customer>0)ov.put("customer_id",customer);ov.put("total",total);ov.put("created_at",new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.getDefault()).format(new Date()));
                long oid=d.insert("orders",null,ov);
                for(String[] f:foods()){int id=Integer.parseInt(f[0]),q=cart.getOrDefault(id,0);if(q>0){double p=Double.parseDouble(f[2]);android.content.ContentValues iv=new android.content.ContentValues();iv.put("order_id",oid);iv.put("food_id",id);iv.put("food_name",f[1]);iv.put("price",p);iv.put("qty",q);iv.put("line_total",p*q);d.insert("order_items",null,iv);}}
                d.setTransactionSuccessful();return oid;
            }finally{d.endTransaction();}
        }
        List<String> recentOrders(){List<String>a=new ArrayList<>();android.database.Cursor c=getReadableDatabase().rawQuery("SELECT o.id,COALESCE(c.name,'Walk-in'),o.total,o.created_at FROM orders o LEFT JOIN customers c ON c.id=o.customer_id ORDER BY o.id DESC LIMIT 30",null);while(c.moveToNext())a.add("#"+c.getInt(0)+"  "+c.getString(1)+"  ₹"+String.format(Locale.US,"%.2f",c.getDouble(2))+"  "+c.getString(3));c.close();return a;}
        int todayOrders(){android.database.Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM orders WHERE date(created_at)=date('now','localtime')",null);c.moveToFirst();int n=c.getInt(0);c.close();return n;}
        double todaySales(){android.database.Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(total),0) FROM orders WHERE date(created_at)=date('now','localtime')",null);c.moveToFirst();double n=c.getDouble(0);c.close();return n;}
    }
}
