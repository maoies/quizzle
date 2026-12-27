grammar quizzle;

script
    : newline* (question newline*)* EOF
    ;

numberList
    :
    text (',' text)*
    ;

question
    : 'T' newline text newline text endOfLine
    | 'N' newline text newline number endOfLine
    | 'S' newline text newline choice+
    | 'M' newline text newline choice+
    ;

choice
    : ('+' | '-') (' ' | '\t')+ text endOfLine
    ;

text
    : ~('\r' | '\n')+
    ;

number
    : ('+' | '-')? NUMBER
    ;

newline
    : '\r'? '\n'
    ;

endOfLine
    : newline
    | EOF
    ;

// Put numbers first so a numeric answer is recognized before generic text.
NUMBER : [0-9]+ ('.' [0-9]+)?;

// Group text together; leave choice markers and leading whitespace separate.
TEXT   : ~[ \t\r\n+-] ~[\r\n+-]*;
