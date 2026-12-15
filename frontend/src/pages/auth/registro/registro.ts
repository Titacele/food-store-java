
import { fetchUsuarios } from "../../../utils/api";
import { saveSession } from "../../../utils/auth";
const form=document.getElementById("form") as HTMLFormElement; const msg=document.getElementById("msg")!;
form.addEventListener("submit", async(e)=>{
 e.preventDefault();
 const fd=new FormData(form); const users=await fetchUsuarios();
 const mail=String(fd.get("mail"));
 if(users.some(u=>u.mail===mail)){ msg.textContent="Ese email ya existe en usuarios.json"; return; }
 const user={id:Date.now(), nombre:String(fd.get("nombre")), apellido:String(fd.get("apellido")), mail, celular:String(fd.get("celular")||""), password:String(fd.get("password")), rol:"USUARIO"} as any;
 saveSession(user); msg.textContent="Registro exitoso (solo sesión local). Redirigiendo...";
 setTimeout(()=>location.href="/src/pages/store/home/index.html",800);
});
