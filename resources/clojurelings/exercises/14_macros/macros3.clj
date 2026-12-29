(ns clojurelings.macros3
  (:require [clojure.test :refer [deftest is]]))

;; Code is data (homoiconicity)! A macro receives its arguments as ordinary
;; Clojure lists, symbols, and numbers, and returns a new list to compile.

;; TODO: Write a macro `(infix expr)` that turns a 3-element infix list
;; `(a op b)` into prefix `(op a b)`—and recursively supports nested infix
;; expressions like `((1 + 2) * (3 + 4))`!
(defmacro infix [expr]
  ___)

;; Don't change the tests below!
(deftest code-as-data-macro-test
  (is (= 3 (infix (1 + 2))))
  (is (= 21 (infix ((1 + 2) * (3 + 4)))))
  (is (= '(+ 1 2) (macroexpand-1 '(infix (1 + 2))))))
