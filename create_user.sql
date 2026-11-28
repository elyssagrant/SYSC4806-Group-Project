cat << EOF > create_user.sql
CREATE USER 'user'@'%' IDENTIFIED BY 'Spr!ngB00t';
GRANT ALL PRIVILEGES ON demo.* TO 'user'@'%';
FLUSH PRIVILEGES;
EOF