SaigaiTask.Class = function(extendsClazz, clazz) {
    if(arguments.length==1) {
	clazz = extendsClazz;
	extendsClazz = null;
    }


    if(extendsClazz) {
	clazz.__proto__ = extendsClazz;
	clazz.prototype = Object.create( extendsClazz && extendsClazz.prototype );
    }

//    return function() {
//	clazz.initialize.apply(this, arguments);
//    };

    var C = clazz.initialize;
    if ( extendsClazz ) C.__proto__ = extendsClazz;
    C.prototype = Object.create( extendsClazz && extendsClazz.prototype );
    C.prototype.constructor = C;

    for(var property in clazz) {
	var value = clazz[property];
        if (value !== undefined) {
            C.prototype[property] = value;
        }	
    }

    C.prototype._super = function() {
	extendsClazz.prototype.constructor.apply(this, arguments);
	return this;
    }

    return C;
};
