import { supabase, isSupabaseConfigured } from './supabase.js';

const demoKey = 'depot-habibi-demo-v1';
const seed = {
  products: [
    { id:'p1', name:'Air Isi Ulang', description:'Air minum isi ulang', unit:'galon', price:6000, stock:100, active:true },
    { id:'p2', name:'Air Mineral Botol 600 ml', description:'Botol 600 ml', unit:'botol', price:3000, stock:48, active:true },
    { id:'p3', name:'Tutup Galon', description:'Tutup galon sekali pakai', unit:'pcs', price:500, stock:200, active:true }
  ],
  orders: [
    { id:'o1', order_code:'DH-DEMO-001', customer_name:'Budi Santoso', customer_phone:'081234567890', customer_address:'Jl. Melati', fulfillment:'delivery', notes:'Antar sore', status:'Selesai', payment_method:'Tunai', payment_status:'Lunas', source:'admin', subtotal:12000, total:12000, created_at:new Date(Date.now()-86400000).toISOString(), items:[{product_name:'Air Isi Ulang',quantity:2,unit:'galon',price:6000,line_total:12000}] },
    { id:'o2', order_code:'DH-DEMO-002', customer_name:'Siti Aminah', customer_phone:'081298765432', customer_address:'Komplek Mawar', fulfillment:'pickup', notes:'', status:'Baru', payment_method:'Belum dibayar', payment_status:'Belum Dibayar', source:'online', subtotal:6000, total:6000, created_at:new Date().toISOString(), items:[{product_name:'Air Isi Ulang',quantity:1,unit:'galon',price:6000,line_total:6000}] }
  ]
};
function loadDemo() {
  try { const raw = localStorage.getItem(demoKey); return raw ? JSON.parse(raw) : structuredClone(seed); }
  catch { return structuredClone(seed); }
}
let demo = loadDemo();
function saveDemo(){ localStorage.setItem(demoKey, JSON.stringify(demo)); }
const sortOrders = a => [...a].sort((x,y)=>new Date(y.created_at)-new Date(x.created_at));
const makeCode = () => `DH-${new Date().toISOString().slice(2,10).replaceAll('-','')}-${Math.random().toString(36).slice(2,6).toUpperCase()}`;

export async function getProducts(){
  if(!isSupabaseConfigured) return demo.products;
  const {data,error}=await supabase.from('products').select('*').order('created_at');
  if(error) throw error; return data||[];
}
export async function saveProduct(product){
  if(!isSupabaseConfigured){
    if(product.id) demo.products=demo.products.map(p=>p.id===product.id?{...p,...product}:p);
    else demo.products.push({...product,id:crypto.randomUUID()});
    saveDemo(); return;
  }
  const payload={name:product.name,description:product.description,unit:product.unit,price:Number(product.price),stock:Number(product.stock),active:product.active??true};
  const q=product.id?supabase.from('products').update(payload).eq('id',product.id):supabase.from('products').insert(payload);
  const {error}=await q; if(error) throw error;
}
export async function getOrders(){
  if(!isSupabaseConfigured) return sortOrders(demo.orders);
  const {data,error}=await supabase.from('orders').select('*, order_items(*)').order('created_at',{ascending:false});
  if(error) throw error;
  return (data||[]).map(o=>({...o,items:o.order_items||[]}));
}
export async function createOrder(order){
  const code=makeCode();
  const items=order.items.map(i=>({...i,line_total:Number(i.price)*Number(i.quantity)}));
  const subtotal=items.reduce((s,i)=>s+i.line_total,0);
  const payload={order_code:code,customer_name:order.customer_name,customer_phone:order.customer_phone,customer_address:order.customer_address||'',fulfillment:order.fulfillment||'delivery',notes:order.notes||'',status:'Baru',payment_method:order.payment_method||'Belum dibayar',payment_status:order.payment_status||'Belum Dibayar',source:order.source||'online',subtotal,total:subtotal};
  if(!isSupabaseConfigured){
    const o={...payload,id:crypto.randomUUID(),created_at:new Date().toISOString(),items:items.map(i=>({...i,id:crypto.randomUUID()}))};
    demo.orders.unshift(o); saveDemo(); return o;
  }
  if (payload.source === 'online') {
    const {data,error}=await supabase.rpc('create_public_order',{
      p_order: {
        customer_name: payload.customer_name,
        customer_phone: payload.customer_phone,
        customer_address: payload.customer_address,
        fulfillment: payload.fulfillment,
        notes: payload.notes
      },
      p_items: items.map(i=>({product_id:i.product_id,quantity:Number(i.quantity)}))
    });
    if(error) throw error;
    return {...data,created_at:new Date().toISOString(),items};
  }
  const {data,error}=await supabase.from('orders').insert(payload).select().single();
  if(error) throw error;
  const rows=items.map(i=>({order_id:data.id,product_id:i.product_id||null,product_name:i.product_name,quantity:Number(i.quantity),unit:i.unit,price:Number(i.price),line_total:Number(i.line_total)}));
  const {error:itemError}=await supabase.from('order_items').insert(rows);
  if(itemError) throw itemError;
  return {...data,items:rows};
}
export async function updateOrder(id, patch){
  if(!isSupabaseConfigured){demo.orders=demo.orders.map(o=>o.id===id?{...o,...patch}:o);saveDemo();return;}
  const {error}=await supabase.from('orders').update(patch).eq('id',id); if(error) throw error;
}
export async function getCustomers(){
  if(!isSupabaseConfigured){
    const map=new Map(); demo.orders.forEach(o=>map.set(o.customer_phone,{name:o.customer_name,phone:o.customer_phone,address:o.customer_address}));
    return [...map.values()];
  }
  const {data,error}=await supabase.from('customers').select('*').order('created_at',{ascending:false});
  if(error) throw error; return data||[];
}
export async function saveCustomer(c){
  if(!isSupabaseConfigured) return;
  const {error}=await supabase.from('customers').upsert({name:c.name,phone:c.phone,address:c.address||''},{onConflict:'phone'});
  if(error) throw error;
}
export function subscribeOrders(callback){
  if(!isSupabaseConfigured) return ()=>{};
  const channel=supabase.channel('depot-orders-live').on('postgres_changes',{event:'*',schema:'public',table:'orders'},callback).subscribe();
  return ()=>supabase.removeChannel(channel);
}
export async function login(email,password){
  if(!isSupabaseConfigured) throw new Error('Mode demo tidak menyediakan login. Konfigurasikan Supabase untuk login admin.');
  const {data,error}=await supabase.auth.signInWithPassword({email,password}); if(error) throw error; return data;
}
export async function logout(){ if(supabase) await supabase.auth.signOut(); }
export async function getSession(){ if(!supabase) return null; const {data}=await supabase.auth.getSession(); return data.session; }
export async function getProfile(userId){
  if(!supabase) return null;
  const {data,error}=await supabase.from('profiles').select('*').eq('id',userId).single();
  if(error) throw error; return data;
}
export function subscribeAuth(callback){
  if(!supabase) return ()=>{};
  const {data}=supabase.auth.onAuthStateChange((_event,session)=>callback(session));
  return ()=>data.subscription.unsubscribe();
}
export { isSupabaseConfigured };
