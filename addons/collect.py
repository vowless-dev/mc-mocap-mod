# collect.py: copies the built jars of the addon projects (addons/<mod>/versions/<version>-<loader>/build/libs)
# to addons/jars/<version>/<loader>, from where the build of Mocap Plus puts them into its jar. Build the addons first.
import os,glob,shutil
A=os.path.dirname(os.path.abspath(__file__)).replace('\\','/')+'/'
shutil.rmtree(A+'jars',ignore_errors=True); n={}
for j in glob.glob(A+'*/versions/*/build/libs/*.jar'):
    if any(x in os.path.basename(j) for x in ('-sources','-official','-dev')): continue
    node=j.replace('\\','/').split('/versions/')[1].split('/')[0]; mc,loader=node.rsplit('-',1)
    d=A+'jars/%s/%s/'%(mc,loader); os.makedirs(d,exist_ok=True); shutil.copy(j,d); n[node]=n.get(node,0)+1
    if mc=='1.20.1' and loader=='forge': # the 1.20.1 Forge build reads the folder neoforge
        d=A+'jars/1.20.1/neoforge/'; os.makedirs(d,exist_ok=True); shutil.copy(j,d)
for k in sorted(n): print(k,n[k])
