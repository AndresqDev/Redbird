package me.qiooip.lazarus.modules.staffcommands.support;

import net.bytebuddy.jar.asm.ClassWriter;
import net.bytebuddy.jar.asm.MethodVisitor;
import net.bytebuddy.jar.asm.Opcodes;
import net.bytebuddy.jar.asm.Type;
import org.bukkit.Server;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Set;

public final class TestServerFactory {

    private static final String CLASS_NAME = "me/qiooip/lazarus/modules/staffcommands/support/GeneratedTestServer";
    private static final String DISPATCH_OWNER = Type.getInternalName(TestStaffCommandsBukkitServer.class);
    private static final String DISPATCH_DESCRIPTOR =
        "(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;";

    private TestServerFactory() {
    }

    public static Server create(Object handler) {
        try {
            ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            writer.visit(Opcodes.V1_5, Opcodes.ACC_PUBLIC, CLASS_NAME, null, "java/lang/Object",
                new String[] { Type.getInternalName(Server.class) });
            writer.visitField(Opcodes.ACC_PUBLIC, "handler", "Ljava/lang/Object;", null, null).visitEnd();
            thisConstructor(writer, CLASS_NAME);
            Set<String> generated = new HashSet<>();
            for(Method method : Server.class.getMethods()) {
                if(Modifier.isStatic(method.getModifiers())) continue;
                if(method.getDeclaringClass() == Object.class) continue;
                if(!generated.add(method.getName() + Type.getMethodDescriptor(method))) continue;
                method(writer, CLASS_NAME, method);
            }
            writer.visitEnd();
            GeneratedLoader loader = new GeneratedLoader(TestServerFactory.class.getClassLoader());
            Class<?> type = loader.define(CLASS_NAME.replace('/', '.'), writer.toByteArray());
            Object instance = type.getDeclaredConstructor().newInstance();
            type.getField("handler").set(instance, handler);
            return (Server) instance;
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    private static void thisConstructor(ClassWriter writer, String className) {
        MethodVisitor mv = writer.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null);
        mv.visitCode();
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(0, 0);
        mv.visitEnd();
    }

    private static void method(ClassWriter writer, String className, Method method) {
        String descriptor = Type.getMethodDescriptor(method);
        Type[] parameterTypes = Type.getArgumentTypes(descriptor);
        Type returnType = Type.getReturnType(descriptor);
        String[] exceptions = new String[method.getExceptionTypes().length];
        for(int index = 0; index < exceptions.length; index++) {
            exceptions[index] = Type.getInternalName(method.getExceptionTypes()[index]);
        }
        MethodVisitor mv = writer.visitMethod(Opcodes.ACC_PUBLIC, method.getName(), descriptor, null, exceptions);
        mv.visitCode();
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitFieldInsn(Opcodes.GETFIELD, className, "handler", "Ljava/lang/Object;");
        mv.visitLdcInsn(method.getName());
        mv.visitLdcInsn(descriptor);
        pushInt(mv, parameterTypes.length);
        mv.visitTypeInsn(Opcodes.ANEWARRAY, "java/lang/Object");
        int slot = 1;
        for(int index = 0; index < parameterTypes.length; index++) {
            mv.visitInsn(Opcodes.DUP);
            pushInt(mv, index);
            loadAndBox(mv, parameterTypes[index], slot);
            mv.visitInsn(Opcodes.AASTORE);
            slot += parameterTypes[index].getSize();
        }
        mv.visitMethodInsn(Opcodes.INVOKESTATIC, DISPATCH_OWNER, "dispatch", DISPATCH_DESCRIPTOR, false);
        unboxAndReturn(mv, returnType);
        mv.visitMaxs(0, 0);
        mv.visitEnd();
    }

    private static void pushInt(MethodVisitor mv, int value) {
        if(value >= -1 && value <= 5) {
            mv.visitInsn(Opcodes.ICONST_0 + value);
        } else if(value >= Byte.MIN_VALUE && value <= Byte.MAX_VALUE) {
            mv.visitIntInsn(Opcodes.BIPUSH, value);
        } else if(value >= Short.MIN_VALUE && value <= Short.MAX_VALUE) {
            mv.visitIntInsn(Opcodes.SIPUSH, value);
        } else {
            mv.visitLdcInsn(value);
        }
    }

    private static void loadAndBox(MethodVisitor mv, Type type, int slot) {
        switch(type.getSort()) {
            case Type.BOOLEAN:
                mv.visitVarInsn(Opcodes.ILOAD, slot);
                box(mv, "java/lang/Boolean", "(Z)Ljava/lang/Boolean;");
                return;
            case Type.BYTE:
                mv.visitVarInsn(Opcodes.ILOAD, slot);
                box(mv, "java/lang/Byte", "(B)Ljava/lang/Byte;");
                return;
            case Type.CHAR:
                mv.visitVarInsn(Opcodes.ILOAD, slot);
                box(mv, "java/lang/Character", "(C)Ljava/lang/Character;");
                return;
            case Type.SHORT:
                mv.visitVarInsn(Opcodes.ILOAD, slot);
                box(mv, "java/lang/Short", "(S)Ljava/lang/Short;");
                return;
            case Type.INT:
                mv.visitVarInsn(Opcodes.ILOAD, slot);
                box(mv, "java/lang/Integer", "(I)Ljava/lang/Integer;");
                return;
            case Type.LONG:
                mv.visitVarInsn(Opcodes.LLOAD, slot);
                box(mv, "java/lang/Long", "(J)Ljava/lang/Long;");
                return;
            case Type.FLOAT:
                mv.visitVarInsn(Opcodes.FLOAD, slot);
                box(mv, "java/lang/Float", "(F)Ljava/lang/Float;");
                return;
            case Type.DOUBLE:
                mv.visitVarInsn(Opcodes.DLOAD, slot);
                box(mv, "java/lang/Double", "(D)Ljava/lang/Double;");
                return;
            default:
                mv.visitVarInsn(Opcodes.ALOAD, slot);
        }
    }

    private static void box(MethodVisitor mv, String owner, String descriptor) {
        mv.visitMethodInsn(Opcodes.INVOKESTATIC, owner, "valueOf", descriptor, false);
    }

    private static void unboxAndReturn(MethodVisitor mv, Type type) {
        switch(type.getSort()) {
            case Type.VOID:
                mv.visitInsn(Opcodes.POP);
                mv.visitInsn(Opcodes.RETURN);
                return;
            case Type.BOOLEAN:
                unbox(mv, "java/lang/Boolean", "booleanValue", "()Z");
                mv.visitInsn(Opcodes.IRETURN);
                return;
            case Type.BYTE:
                unbox(mv, "java/lang/Byte", "byteValue", "()B");
                mv.visitInsn(Opcodes.IRETURN);
                return;
            case Type.CHAR:
                unbox(mv, "java/lang/Character", "charValue", "()C");
                mv.visitInsn(Opcodes.IRETURN);
                return;
            case Type.SHORT:
                unbox(mv, "java/lang/Short", "shortValue", "()S");
                mv.visitInsn(Opcodes.IRETURN);
                return;
            case Type.INT:
                unbox(mv, "java/lang/Integer", "intValue", "()I");
                mv.visitInsn(Opcodes.IRETURN);
                return;
            case Type.LONG:
                unbox(mv, "java/lang/Long", "longValue", "()J");
                mv.visitInsn(Opcodes.LRETURN);
                return;
            case Type.FLOAT:
                unbox(mv, "java/lang/Float", "floatValue", "()F");
                mv.visitInsn(Opcodes.FRETURN);
                return;
            case Type.DOUBLE:
                unbox(mv, "java/lang/Double", "doubleValue", "()D");
                mv.visitInsn(Opcodes.DRETURN);
                return;
            default:
                mv.visitTypeInsn(Opcodes.CHECKCAST, type.getInternalName());
                mv.visitInsn(Opcodes.ARETURN);
        }
    }

    private static void unbox(MethodVisitor mv, String owner, String method, String descriptor) {
        mv.visitTypeInsn(Opcodes.CHECKCAST, owner);
        mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, owner, method, descriptor, false);
    }

    private static final class GeneratedLoader extends ClassLoader {

        private GeneratedLoader(ClassLoader parent) {
            super(parent);
        }

        private Class<?> define(String name, byte[] bytes) {
            return this.defineClass(name, bytes, 0, bytes.length);
        }
    }
}
