(ns clojurelings.expressions3
  (:require [clojure.string :as str]
            [clojure.test :refer [deftest is]]))

(defn greet [name]
  (str "Hello, " name "!"))

(defn normalize-code [s]
  (str/upper-case (str/trim s)))

(defn format-tags [tags]
  (str/join ", " tags))

(deftest strings-test
  (is (= "Hello, Ada!" (greet "Ada")))
  (is (= "ABC-123" (normalize-code "  abc-123 \n ")))
  (is (= "clojure, lisp, jvm" (format-tags ["clojure" "lisp" "jvm"]))))
