
import { fetchUsuarios } from "../../../utils/api";
import { saveSession } from "../../../utils/auth";
const form=document.getElementById("form") as HTMLFormElement;
const msg=document.getElementById("msg")!;
form.addEventListener("submit", async(e)=>{
 e.preventDefault();
 const fd=new FormData(form); const mail=String(fd.get("mail")); const password=String(fd.get("password"));
 const users=await fetchUsuarios();
 const user=users.find(u=>u.mail===mail && u.password===password);
 if(!user){ msg.textContent="Credenciales incorrectas"; return; }
 saveSession(user);
 window.location.href=user.rol==="ADMIN"?"/src/pages/admin/adminHome/index.html":"/src/pages/store/home/index.html";
});
