(ns clojurelings.expressions3
  (:require [clojure.string :as str]
            [clojure.test :refer [deftest is]]))

;; Strings in Clojure are immutable JVM Strings. `str` joins any values
;; (skipping `nil`), and `clojure.string` provides pure string operations.

;; TODO: Return "Hello, <name>!" using `str`.
(defn greet [name]
  ___)

;; TODO: Trim whitespace and convert `s` to uppercase.
(defn normalize-code [s]
  ___)

;; TODO: Join a sequence of tags with ", ".
(defn format-tags [tags]
  ___)

;; Don't change the tests below!
(deftest strings-test
  (is (= "Hello, Ada!" (greet "Ada")))
  (is (= "ABC-123" (normalize-code "  abc-123 \n ")))
  (is (= "clojure, lisp, jvm" (format-tags ["clojure" "lisp" "jvm"]))))
